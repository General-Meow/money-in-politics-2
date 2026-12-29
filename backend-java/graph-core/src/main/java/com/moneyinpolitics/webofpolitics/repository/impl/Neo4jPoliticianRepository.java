package com.moneyinpolitics.webofpolitics.repository.impl;

import static com.moneyinpolitics.webofpolitics.repository.impl.Neo4jSupport.text;

import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import java.util.List;
import java.util.Map;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Repository;

/**
 * Neo4j-backed politician repository (Story 1.1).
 *
 * <p>Graph shape seeded by {@code SeedLoader}: {@code (:Politician
 * {id})}-[:AFFILIATED_WITH]->{:PoliticalParty}, {@code (:Donor)-[:FROM_DONOR]->(:Donation
 * {ecRef})}-[:TO_RECIPIENT]->(:Politician|:PoliticalParty).
 */
@Repository
public class Neo4jPoliticianRepository implements PoliticianRepository {

  private static final String SUMMARY_PROJECTION =
      """
      p.id AS id, p.name AS name, p.role AS role,
      p.constituency AS constituency, p.party AS party, p.jurisdiction AS jurisdiction
      """;

  private final Driver driver;

  public Neo4jPoliticianRepository(Driver driver) {
    this.driver = driver;
  }

  @Override
  public List<PoliticianSummary> findByPartialNameOrConstituency(String query) {
    String cypher =
        """
        MATCH (p:Politician)
        WHERE toLower(p.name) CONTAINS toLower($q)
           OR toLower(coalesce(p.constituency, '')) CONTAINS toLower($q)
        RETURN %s
        ORDER BY p.name
        LIMIT 25
        """
            .formatted(SUMMARY_PROJECTION);
    try (Session session = driver.session()) {
      return session.run(cypher, Map.of("q", query)).list(this::toSummary);
    }
  }

  @Override
  public List<PoliticianSummary> findAll() {
    String cypher =
        """
        MATCH (p:Politician)
        RETURN %s
        ORDER BY p.name
        """
            .formatted(SUMMARY_PROJECTION);
    try (Session session = driver.session()) {
      return session.run(cypher).list(this::toSummary);
    }
  }

  @Override
  public PoliticianSummary findById(String id) {
    String cypher =
        """
        MATCH (p:Politician {id: $id})
        RETURN %s
        """
            .formatted(SUMMARY_PROJECTION);
    try (Session session = driver.session()) {
      return session.run(cypher, Map.of("id", id)).list().stream()
          .findFirst()
          .map(this::toSummary)
          .orElse(null);
    }
  }

  private PoliticianSummary toSummary(Record record) {
    PoliticianSummary summary = new PoliticianSummary();
    summary.setId(text(record.get("id")));
    summary.setName(text(record.get("name")));
    summary.setRole(text(record.get("role")));
    summary.setConstituency(text(record.get("constituency")));
    summary.setParty(text(record.get("party")));
    summary.setJurisdiction(text(record.get("jurisdiction")));
    return summary;
  }
}
