package com.moneyinpolitics.webofpolitics.seed;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Repository;

/**
 * Write side of the seed loader (Story 1.1, FR-1).
 *
 * <p>Every write is a MERGE keyed on a stable id (member id, party slug, EC
 * register reference), so the loader is re-runnable against a populated graph
 * without duplicating records (ticket risk check). Each record stores source
 * attribution and fetch date (INV-2).
 */
@Repository
public class SeedGraphRepository {

  public static final String SOURCE_PARLIAMENT = "parliament.uk member data (Members API)";
  public static final String SOURCE_EC_REGISTER = "Electoral Commission donations register";
  public static final String SOURCE_COMMONS_VOTES =
      "Commons Votes API (commonsvotes-api.parliament.uk)";

  private final Driver driver;

  public SeedGraphRepository(Driver driver) {
    this.driver = driver;
  }

  /** Uniqueness constraints that make re-runs idempotent. */
  public void ensureConstraints() {
    try (Session session = driver.session()) {
      session.run(
          "CREATE CONSTRAINT politician_id_unique IF NOT EXISTS "
              + "FOR (p:Politician) REQUIRE p.id IS UNIQUE");
      session.run(
          "CREATE CONSTRAINT party_id_unique IF NOT EXISTS "
              + "FOR (pa:PoliticalParty) REQUIRE pa.id IS UNIQUE");
      session.run("CREATE CONSTRAINT donor_id_unique IF NOT EXISTS "
          + "FOR (d:Donor) REQUIRE d.id IS UNIQUE");
      session.run(
          "CREATE CONSTRAINT donation_ecref_unique IF NOT EXISTS "
              + "FOR (don:Donation) REQUIRE don.ecRef IS UNIQUE");
      session.run("CREATE CONSTRAINT vote_id_unique IF NOT EXISTS "
          + "FOR (v:Vote) REQUIRE v.id IS UNIQUE");
    }
  }

  /**
   * Upsert one politician from the Members API (Story 1.1, FR-1).
   *
   * @param id stable member-based node id
   * @param name display name
   * @param role membership role
   * @param constituency constituency name
   * @param party latest party name
   * @param jurisdiction house jurisdiction
   * @param fetchedAt when the source record was fetched
   */
  public void upsertPolitician(
      String id,
      String name,
      String role,
      String constituency,
      String party,
      String jurisdiction,
      Instant fetchedAt) {
    try (Session session = driver.session()) {
      session.run(
          """
          MERGE (p:Politician {id: $id})
          SET p.name = $name, p.role = $role,
              p.constituency = $constituency, p.party = $party,
              p.jurisdiction = $jurisdiction,
              p.source = $source, p.fetchedAt = datetime($fetchedAt)
          """,
          Map.of(
              "id",
              id,
              "name",
              name,
              "role",
              role,
              "constituency",
              constituency == null ? "" : constituency,
              "party",
              party == null ? "" : party,
              "jurisdiction",
              jurisdiction,
              "source",
              SOURCE_PARLIAMENT,
              "fetchedAt",
              fetchedAt.toString()));
    }
  }

  /**
   * Upsert one political party (Story 1.1, FR-1).
   *
   * @param id stable slug-based node id
   * @param name party name
   * @param fetchedAt when the source record was fetched
   */
  public void upsertParty(String id, String name, Instant fetchedAt) {
    try (Session session = driver.session()) {
      session.run(
          """
          MERGE (pa:PoliticalParty {id: $id})
          SET pa.name = $name,
              pa.source = $source, pa.fetchedAt = datetime($fetchedAt)
          """,
          Map.of(
              "id",
              id,
              "name",
              name,
              "source",
              "party names from " + SOURCE_PARLIAMENT + " and " + SOURCE_EC_REGISTER,
              "fetchedAt",
              fetchedAt.toString()));
    }
  }

  /**
   * Link a politician to their party (Story 1.1, FR-1).
   *
   * @param politicianId stable politician node id
   * @param partyId stable party node id
   */
  public void affiliatePoliticianToParty(String politicianId, String partyId) {
    try (Session session = driver.session()) {
      session.run(
          """
          MATCH (p:Politician {id: $politicianId})
          MATCH (pa:PoliticalParty {id: $partyId})
          MERGE (p)-[:AFFILIATED_WITH]->(pa)
          """,
          Map.of("politicianId", politicianId, "partyId", partyId));
    }
  }

  /**
   * Upsert one donor node (Story 1.1, FR-1).
   *
   * @param id stable donor node id
   * @param name donor name
   * @param entityType mapped entity type name (COMPANY, INDIVIDUAL,
   *     POLITICAL_PARTY, DONOR)
   * @param donorStatus raw EC DonorStatus
   * @param fetchedAt when the source record was fetched
   */
  public void upsertDonor(
      String id, String name, String entityType, String donorStatus, Instant fetchedAt) {
    try (Session session = driver.session()) {
      session.run(
          """
          MERGE (d:Donor {id: $id})
          SET d.name = $name, d.entityType = $entityType, d.donorStatus = $donorStatus,
              d.source = $source, d.fetchedAt = datetime($fetchedAt)
          """,
          Map.of(
              "id",
              id,
              "name",
              name,
              "entityType",
              entityType,
              "donorStatus",
              donorStatus == null ? "" : donorStatus,
              "source",
              SOURCE_EC_REGISTER,
              "fetchedAt",
              fetchedAt.toString()));
    }
  }

  /**
   * Upsert one registered donation and its donor/recipient edges.
   *
   * <p>The donor node is (re)created here when absent, so it carries the same
   * source attribution and fetch date as the donation record (Story 4.1
   * follow-up: donor nodes previously lacked provenance).
   *
   * @param recipientLabel {@code "Politician"} or {@code "PoliticalParty"}
   * @param recipientId stable id of the recipient node
   */
  public void upsertDonation(
      String ecRef,
      String donorId,
      String donorName,
      String entityType,
      String donorStatus,
      String recipientLabel,
      String recipientId,
      double amount,
      LocalDate date,
      String accountingUnit,
      String recipientType,
      Instant fetchedAt) {
    // recipientLabel is one of two fixed literals chosen here — never user input.
    String matchRecipient =
        "PoliticalParty".equals(recipientLabel)
            ? "MATCH (r:PoliticalParty {id: $recipientId})"
            : "MATCH (r:Politician {id: $recipientId})";
    String cypher =
        """
        MERGE (don:Donation {ecRef: $ecRef})
        SET don.amount = $amount,
            don.dateReceived = date($date),
            don.currency = 'GBP',
            don.accountingUnit = $accountingUnit,
            don.recipientType = $recipientType,
            don.source = $source,
            don.fetchedAt = datetime($fetchedAt)
        WITH don
        MERGE (d:Donor {id: $donorId})
        SET d.name = $donorName, d.entityType = $entityType, d.donorStatus = $donorStatus,
            d.source = $source, d.fetchedAt = datetime($fetchedAt)
        MERGE (d)-[:FROM_DONOR]->(don)
        WITH don, d
        """
            + matchRecipient
            + """
            MERGE (don)-[:TO_RECIPIENT]->(r)
            """;
    Map<String, Object> params = new HashMap<>();
    params.put("ecRef", ecRef);
    params.put("amount", amount);
    params.put("date", date == null ? null : date.toString());
    params.put("accountingUnit", accountingUnit == null ? "" : accountingUnit);
    params.put("recipientType", recipientType);
    params.put("source", SOURCE_EC_REGISTER);
    params.put("fetchedAt", fetchedAt.toString());
    params.put("donorId", donorId);
    params.put("donorName", donorName == null ? "" : donorName);
    params.put("entityType", entityType);
    params.put("donorStatus", donorStatus == null ? "" : donorStatus);
    params.put("recipientId", recipientId);
    try (Session session = driver.session()) {
      session.run(cypher, params);
    }
  }

  /**
   * Upsert one division vote by a politician and link it (Story 3.1).
   *
   * <p>Vote ids are per member + division, so re-runs update rather than
   * duplicate. The topic is classified at seed time (see {@link VoteTopics}).
   */
  public void upsertVote(
      String politicianId,
      long memberId,
      long divisionId,
      String title,
      String topic,
      String outcome,
      LocalDate voteDate,
      Instant fetchedAt) {
    Map<String, Object> params = new HashMap<>();
    params.put("voteId", voteId(memberId, divisionId));
    params.put("memberId", memberId);
    params.put("divisionId", divisionId);
    params.put("title", title == null ? "" : title);
    params.put("topic", topic);
    params.put("outcome", outcome);
    params.put("date", voteDate == null ? null : voteDate.toString());
    params.put("source", SOURCE_COMMONS_VOTES);
    params.put("fetchedAt", fetchedAt.toString());
    params.put("politicianId", politicianId);
    try (Session session = driver.session()) {
      session.run(
          """
          MERGE (v:Vote {id: $voteId})
          SET v.memberId = $memberId, v.divisionId = $divisionId,
              v.title = $title, v.topic = $topic, v.outcome = $outcome,
              v.voteDate = date($date),
              v.source = $source, v.fetchedAt = datetime($fetchedAt)
          WITH v
          MATCH (p:Politician {id: $politicianId})
          MERGE (p)-[:VOTED_IN]->(v)
          """,
          params);
    }
  }

  /** Stable node id for a division vote: member + division. */
  public static String voteId(long memberId, long divisionId) {
    return "vote-" + memberId + "-" + divisionId;
  }

  /** Stable node id for an EC party name. */
  public static String partyId(String partyName) {
    return "party-" + slug(partyName);
  }

  /** Stable node id for an EC donor: EC donor id when present, else name slug. */
  public static String donorId(String ecDonorId, String donorName) {
    if (ecDonorId != null && !ecDonorId.isBlank()) {
      return "donor-ec-" + ecDonorId.trim();
    }
    return "donor-name-" + slug(donorName);
  }

  static String slug(String value) {
    return value.toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "-")
        .replaceAll("(^-|-$)", "");
  }

  /**
   * Map an EC DonorStatus to the platform EntityType name used for badges.
   * Ticket FR-2 badges: Company, Individual, Political Party; anything else
   * falls back to DONOR (the raw DonorStatus is kept for display).
   */
  public static String mapEntityType(String donorStatus) {
    if (donorStatus == null) {
      return "DONOR";
    }
    String s = donorStatus.toLowerCase(Locale.ROOT);
    if (s.contains("company")) {
      return "COMPANY";
    }
    if (s.contains("individual")) {
      return "INDIVIDUAL";
    }
    if (s.contains("party")) {
      return "POLITICAL_PARTY";
    }
    return "DONOR";
  }
}