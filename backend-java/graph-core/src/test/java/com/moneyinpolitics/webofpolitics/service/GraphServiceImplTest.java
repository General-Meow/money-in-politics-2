package com.moneyinpolitics.webofpolitics.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.Map;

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

import com.moneyinpolitics.webofpolitics.model.GraphData;
import com.moneyinpolitics.webofpolitics.service.impl.GraphServiceImpl;

/**
 * Integration tests for the Story 2.1 exploration graph against a real
 * Neo4j: the centre node plus dated donation edges and an undated party
 * affiliation edge, and the 404/400 failure paths.
 */
@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class GraphServiceImplTest {

    @Container
    private final Neo4jContainer<?> neo4j =
            new Neo4jContainer<>("neo4j:5.20-community").withAdminPassword("password");

    private Driver driver;
    private GraphServiceImpl service;

    @BeforeEach
    void setUp() {
        driver = GraphDatabase.driver(neo4j.getBoltUrl(), AuthTokens.basic("neo4j", "password"));
        try (Session session = driver.session()) {
            session.run("MATCH (n) DETACH DELETE n");
            session.run("""
                    MERGE (p:Politician {id: 'mp-1'}) SET p.name = 'Alex Member'
                    MERGE (party:PoliticalParty {id: 'party-lab'}) SET party.name = 'Labour Party'
                    MERGE (p)-[:AFFILIATED_WITH]->(party)
                    MERGE (d:Donor {id: 'donor-1'}) SET d.name = 'Acme Corp', d.entityType = 'COMPANY'
                    MERGE (don:Donation {ecRef: 'C1'})
                    SET don.amount = 1000, don.dateReceived = date('2024-05-01')
                    MERGE (d)-[:FROM_DONOR]->(don)
                    MERGE (don)-[:TO_RECIPIENT]->(p)
                    """);
        }
        service = new GraphServiceImpl(driver);
    }

    @Test
    void exploreReturnsCentreDonationAndPartyEdges() {
        GraphData data = service.exploreGraph("mp-1");

        assertThat(data.getCenterNodeId()).isEqualTo("mp-1");
        assertThat(data.getCenterEntityName()).isEqualTo("Alex Member");

        // Centre + donor + party.
        assertThat(data.getNodes()).extracting(GraphData.NodeData::getId)
                .containsExactlyInAnyOrder("mp-1", "donor-1", "party-lab");
        assertThat(data.getNodes()).filteredOn(n -> n.getId().equals("mp-1"))
                .allSatisfy(n -> assertThat(n.getEntityType()).isEqualTo("POLITICIAN"));
        assertThat(data.getNodes()).filteredOn(n -> n.getId().equals("donor-1"))
                .allSatisfy(n -> assertThat(n.getEntityType()).isEqualTo("COMPANY"));

        // Donation edge carries its date; party edge is undated.
        GraphData.EdgeData donation = data.getEdges().stream()
                .filter(e -> "donation".equals(e.getRelationshipType())).findFirst().orElseThrow();
        assertThat(donation.getSource()).isEqualTo("donor-1");
        assertThat(donation.getTarget()).isEqualTo("mp-1");
        assertThat(donation.getStartDate()).isEqualTo(LocalDate.of(2024, 5, 1));

        GraphData.EdgeData party = data.getEdges().stream()
                .filter(e -> "party_affiliation".equals(e.getRelationshipType())).findFirst().orElseThrow();
        assertThat(party.getSource()).isEqualTo("mp-1");
        assertThat(party.getTarget()).isEqualTo("party-lab");
        assertThat(party.getStartDate()).isNull();
    }

    @Test
    void exploreUnknownIdThrowsNotFound() {
        assertThatThrownBy(() -> service.exploreGraph("mp-nope"))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(404));
    }

    @Test
    void exploreBlankIdThrowsBadRequest() {
        assertThatThrownBy(() -> service.exploreGraph("   "))
                .isInstanceOfSatisfying(ResponseStatusException.class,
                        e -> assertThat(e.getStatusCode().value()).isEqualTo(400));
    }
}
