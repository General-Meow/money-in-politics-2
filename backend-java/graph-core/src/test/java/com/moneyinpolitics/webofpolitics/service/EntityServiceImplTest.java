package com.moneyinpolitics.webofpolitics.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.neo4j.driver.Session;
import org.testcontainers.containers.Neo4jContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.EntityProfile;
import com.moneyinpolitics.webofpolitics.seed.SeedGraphRepository;
import com.moneyinpolitics.webofpolitics.service.impl.EntityServiceImpl;

/**
 * Integration tests for the Story 4.1 entity profile against a real
 * Neo4j: donor and party profiles with connections and source
 * attribution, plus the 404/400 failure paths.
 */
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class EntityServiceImplTest {

    @Container
    private final Neo4jContainer<?> neo4j =
            new Neo4jContainer<>("neo4j:5.20-community").withAdminPassword("password");

    private Driver driver;
    private EntityServiceImpl service;

    @BeforeEach
    void setUp() {
        driver = GraphDatabase.driver(neo4j.getBoltUrl(), AuthTokens.basic("neo4j", "password"));
        try (Session session = driver.session()) {
            session.run("MATCH (n) DETACH DELETE n");
            session.run("""
                    MERGE (p:Politician {id: 'mp-1'}) SET p.name = 'Alex Member'
                    MERGE (party:PoliticalParty {id: 'party-lab'})
                    SET party.name = 'Labour Party',
                        party.source = 'party names from parliament.uk member data (Members API)',
                        party.fetchedAt = datetime('2026-01-02T03:04:05Z')
                    MERGE (p)-[:AFFILIATED_WITH]->(party)
                    MERGE (d:Donor {id: 'donor-1'})
                    SET d.name = 'Acme Corp', d.entityType = 'COMPANY',
                        d.donorStatus = 'Limited Company',
                        d.source = 'Electoral Commission donations register',
                        d.fetchedAt = datetime('2026-01-01T00:00:00Z')
                    MERGE (don:Donation {ecRef: 'C1'})
                    SET don.amount = 1000, don.dateReceived = date('2024-05-01')
                    MERGE (d)-[:FROM_DONOR]->(don)
                    MERGE (don)-[:TO_RECIPIENT]->(p)
                    MERGE (don2:Donation {ecRef: 'C2'})
                    SET don2.amount = 500, don2.dateReceived = date('2025-06-15')
                    MERGE (d)-[:FROM_DONOR]->(don2)
                    MERGE (don2)-[:TO_RECIPIENT]->(party)
                    """);
        }
        service = new EntityServiceImpl(driver);
    }

    @Test
    void profileReturnsDonorWithConnectionsAndAttribution() {
        EntityProfile profile = service.getEntityProfile("company", "donor-1");

        assertThat(profile.getEntityId()).isEqualTo("donor-1");
        assertThat(profile.getName()).isEqualTo("Acme Corp");
        assertThat(profile.getEntityType()).isEqualTo("COMPANY");
        assertThat(profile.getDonorStatus()).isEqualTo("Limited Company");
        assertThat(profile.getSource()).isEqualTo("Electoral Commission donations register");
        assertThat(profile.getSourceFetchedAt()).isNotBlank();
        assertThat(profile.getExternalLinks()).isEmpty();

        // Connections: the donated-to politician and the donated-to party.
        assertThat(profile.getConnections()).extracting(c -> c.getEntityId())
                .containsExactlyInAnyOrder("mp-1", "party-lab");
        assertThat(profile.getConnections())
                .filteredOn(c -> "mp-1".equals(c.getEntityId()))
                .allSatisfy(c -> {
                    assertThat(c.getEntityName()).isEqualTo("Alex Member");
                    assertThat(c.getEntityType()).isEqualTo("POLITICIAN");
                    assertThat(c.getRelationshipType()).isEqualTo("donation");
                });
        assertThat(profile.getConnections())
                .filteredOn(c -> "party-lab".equals(c.getEntityId()))
                .allSatisfy(c -> assertThat(c.getRelationshipType()).isEqualTo("donation"));
    }

    @Test
    void profileReturnsPartyWithAffiliatedPoliticians() {
        EntityProfile profile = service.getEntityProfile("political_party", "party-lab");

        assertThat(profile.getName()).isEqualTo("Labour Party");
        assertThat(profile.getEntityType()).isEqualTo("POLITICAL_PARTY");
        assertThat(profile.getSource()).isNotBlank();
        assertThat(profile.getConnections()).singleElement()
                .satisfies(c -> {
                    assertThat(c.getEntityId()).isEqualTo("mp-1");
                    assertThat(c.getEntityType()).isEqualTo("POLITICIAN");
                    assertThat(c.getRelationshipType()).isEqualTo("party_affiliation");
                });
    }

    @Test
    void profileForDonorWithoutDonorStatusKeepsEntityType() {
        try (Session session = driver.session()) {
            session.run("""
                    MERGE (d:Donor {id: 'donor-plain'})
                    SET d.name = 'Some Donor', d.source = 'src',
                        d.fetchedAt = datetime('2026-01-01T00:00:00Z')
                    """);
        }
        EntityProfile profile = service.getEntityProfile("donor", "donor-plain");

        assertThat(profile.getEntityType()).isEqualTo("DONOR");
        assertThat(profile.getDonorStatus()).isNull();
        assertThat(profile.getConnections()).isEmpty();
    }

    @Test
    void profileFallsBackToDonationProvenanceWhenDonorNodeLacksSource() {
      // The seed's donation upsert creates donor nodes without source or
      // fetchedAt; attribution must still resolve from the EC register and
      // the donation records.
      try (Session session = driver.session()) {
        session.run("""
                MERGE (d:Donor {id: 'donor-nosrc'})
                SET d.name = 'Bare Donor', d.entityType = 'COMPANY'
                MERGE (don:Donation {ecRef: 'C9'})
                SET don.amount = 10, don.dateReceived = date('2024-01-01'),
                    don.fetchedAt = datetime('2026-02-02T02:02:02Z')
                MERGE (d)-[:FROM_DONOR]->(don)
                """);
      }
      EntityProfile profile = service.getEntityProfile("company", "donor-nosrc");

      assertThat(profile.getSource())
              .isEqualTo(SeedGraphRepository.SOURCE_EC_REGISTER);
      assertThat(profile.getSourceFetchedAt()).isEqualTo("2026-02-02T02:02:02Z");
    }

    @Test
    void unknownIdThrowsNotFound() {
        assertThatThrownBy(() -> service.getEntityProfile("company", "donor-nope"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void blankIdThrowsBadRequest() {
        assertThatThrownBy(() -> service.getEntityProfile("company", "   "))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(400));
    }
}