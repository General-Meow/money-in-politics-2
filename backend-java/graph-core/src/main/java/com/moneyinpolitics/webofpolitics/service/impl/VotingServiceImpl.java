package com.moneyinpolitics.webofpolitics.service.impl;

import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.InfluenceDonorShare;
import com.moneyinpolitics.webofpolitics.dto.InfluenceRelationshipCount;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.dto.VotingRecord;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.repository.DonationRepository;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import com.moneyinpolitics.webofpolitics.service.VotingService;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Voting service implementation (Story 3.1, FR-9; Story 3.3, FR-13): reads the division votes
 * seeded by {@code SeedLoader} from the Commons Votes API, newest first, and scores every
 * politician for the influence rankings.
 */
@Service
public class VotingServiceImpl implements VotingService {

  /** FR-13 breakdown: the ranking entry expands to the top 5 donors. */
  private static final int TOP_DONOR_BREAKDOWN_LIMIT = 5;

  private final PoliticianRepository politicianRepository;
  private final DonationRepository donationRepository;
  private final Driver driver;

  /** Wires the repositories and the Neo4j driver used by the voting reads. */
  public VotingServiceImpl(
      PoliticianRepository politicianRepository,
      DonationRepository donationRepository,
      Driver driver) {
    this.politicianRepository = politicianRepository;
    this.donationRepository = donationRepository;
    this.driver = driver;
  }

  @Override
  public VotingRecordResponse getVotingRecord(String politicianId) {
    PoliticianSummary summary = politicianRepository.findById(politicianId);
    if (summary == null) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Politician not found: " + politicianId);
    }
    List<VotingRecord> records = new ArrayList<>();
    TreeSet<String> topics = new TreeSet<>();
    LocalDate fetchedAt = null;
    try (Session session = driver.session()) {
      var result =
          session.run(
              """
              MATCH (p:Politician {id: $id})-[:VOTED_IN]->(v:Vote)
              RETURN v.divisionId AS divisionId, v.title AS title, v.topic AS topic,
                     v.outcome AS outcome, v.voteDate AS voteDate,
                     toString(max(v.fetchedAt)) AS fetchedAt
              ORDER BY v.voteDate DESC, v.divisionId DESC
              """,
              Map.of("id", politicianId));
      while (result.hasNext()) {
        var rec = result.next();
        VotingRecord record = new VotingRecord();
        record.setDivisionId(rec.get("divisionId").asLong());
        record.setTitle(text(rec.get("title")));
        record.setTopic(text(rec.get("topic")));
        record.setOutcome(text(rec.get("outcome")));
        record.setVoteDate(rec.get("voteDate").isNull() ? null : rec.get("voteDate").asLocalDate());
        records.add(record);
        if (record.getTopic() != null) {
          topics.add(record.getTopic());
        }
        if (fetchedAt == null && !rec.get("fetchedAt").isNull()) {
          // Same pattern as the donation overview: the datetime is
          // stringified in Cypher and the date part parsed here.
          String iso = rec.get("fetchedAt").asString();
          fetchedAt = LocalDate.parse(iso.substring(0, 10));
        }
      }
    }
    VotingRecordResponse response = new VotingRecordResponse();
    response.setPoliticianId(politicianId);
    response.setPoliticianName(summary.getName());
    response.setRecords(records);
    response.setTopics(new ArrayList<>(topics));
    response.setTotal(records.size());
    response.setDataFetchedAt(fetchedAt);
    return response;
  }

  private static String text(Value value) {
    return value == null || value.isNull() ? null : value.asString();
  }

  // ---- Story 3.3 (FR-13): influence scores ------------------------------

  @Override
  public List<PoliticianInfluenceScore> getInfluenceRankings() {
    List<PoliticianInfluenceScore> scores = new ArrayList<>();
    for (PoliticianSummary summary : politicianRepository.findAll()) {
      scores.add(scorePolitician(summary));
    }
    return sortInfluenceRankings(scores);
  }

  /**
   * Ranked list order: combined score descending, insufficient-data last, then name so the ordering
   * is stable. Extracted for unit testing.
   */
  static List<PoliticianInfluenceScore> sortInfluenceRankings(
      List<PoliticianInfluenceScore> scores) {
    scores.sort(
        Comparator.comparing((PoliticianInfluenceScore s) -> s.isInsufficientData())
            .thenComparing(s -> -scoreOf(s))
            .thenComparing(
                PoliticianInfluenceScore::getName,
                Comparator.nullsLast(Comparator.naturalOrder())));
    return scores;
  }

  @Override
  public PoliticianInfluenceScore getInfluenceScore(String politicianId) {
    PoliticianSummary summary = politicianRepository.findById(politicianId);
    if (summary == null) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Politician not found: " + politicianId);
    }
    return scorePolitician(summary);
  }

  /**
   * Scores one politician. Honest-by-construction: a politician with no donations or no connections
   * gets {@code insufficientData} instead of a misleading number (FR-13 failure case).
   */
  private PoliticianInfluenceScore scorePolitician(PoliticianSummary summary) {
    DonationOverview overview = donationRepository.getDonationOverview(summary.getId());
    List<TopDonor> topDonors =
        donationRepository.getTopDonorsForPolitician(summary.getId(), TOP_DONOR_BREAKDOWN_LIMIT);
    Map<String, Integer> relationshipCounts = new LinkedHashMap<>();
    Set<String> categories = new TreeSet<>();
    collectConnectionCounts(summary.getId(), relationshipCounts, categories);
    return assembleInfluenceScore(summary, overview, topDonors, relationshipCounts, categories);
  }

  /**
   * Pure scoring assembly (no I/O) so the formula is unit-testable without a Neo4j driver. See
   * {@link PoliticianInfluenceScore} for the formulas.
   */
  PoliticianInfluenceScore assembleInfluenceScore(
      PoliticianSummary summary,
      DonationOverview overview,
      List<TopDonor> topDonors,
      Map<String, Integer> relationshipCounts,
      Set<String> categories) {
    PoliticianInfluenceScore score = new PoliticianInfluenceScore();
    score.setId(summary.getId());
    score.setName(summary.getName());
    score.setParty(summary.getParty());
    score.setConstituency(summary.getConstituency());

    score.setTotalDonationsReceived(
        overview == null || overview.getTotalDonationsReceived() == null
            ? 0.0
            : overview.getTotalDonationsReceived().doubleValue());
    score.setUniqueDonorCount(overview == null ? 0 : overview.getUniqueDonorCount());
    score.setRelationshipTypeCounts(
        relationshipCounts == null
            ? List.of()
            : relationshipCounts.entrySet().stream()
                .map(e -> new InfluenceRelationshipCount(e.getKey(), e.getValue()))
                .toList());

    boolean hasConnections = relationshipCounts != null && !relationshipCounts.isEmpty();
    boolean hasDonations =
        overview != null
            && overview.getTotalDonationsReceived() != null
            && overview.getTotalDonationsReceived().signum() > 0;
    if (!hasDonations || !hasConnections) {
      score.setInsufficientData(true);
      return score;
    }

    // Concentration: top-5 donors' share of total donations, 0-100.
    double total = overview.getTotalDonationsReceived().doubleValue();
    double topSum =
        topDonors.stream()
            .mapToDouble(
                donor ->
                    donor.getTotalAmount() == null ? 0.0 : donor.getTotalAmount().doubleValue())
            .sum();
    int concentration = total <= 0 ? 0 : (int) Math.round(topSum / total * 100.0);
    concentration = Math.min(100, Math.max(0, concentration));

    List<InfluenceDonorShare> shares = new ArrayList<>();
    for (TopDonor donor : topDonors) {
      InfluenceDonorShare share = new InfluenceDonorShare();
      share.setDonorId(donor.getDonorId());
      share.setDonorName(donor.getDonorName());
      share.setEntityType(donor.getEntityType());
      share.setTotalAmount(donor.getTotalAmount());
      share.setPercentage(
          total <= 0
              ? 0.0
              : Math.round(
                      (donor.getTotalAmount() == null ? 0.0 : donor.getTotalAmount().doubleValue())
                          / total
                          * 1000.0)
                  / 10.0);
      shares.add(share);
    }
    score.setTopDonors(shares);

    // Diversity: distinct relationship types + entity categories, scaled.
    int diversity = Math.min(100, relationshipCounts.size() * 20 + categories.size() * 10);

    score.setDonorConcentrationScore(concentration);
    score.setConnectionDiversityScore(diversity);
    score.setCombinedInfluenceScore((int) Math.round((concentration + diversity) / 2.0));
    return score;
  }

  /**
   * Distinct connected entity counts per relationship category and the distinct entity categories
   * among connected nodes. One query over the three edge shapes a politician can have in the seeded
   * graph: direct donations, party affiliation, family ties. Party-path donations are donor→party
   * edges, not edges of the politician, so they are not counted here (the donation overview already
   * surfaces them).
   */
  private void collectConnectionCounts(
      String politicianId, Map<String, Integer> relationshipCounts, Set<String> categories) {
    String cypher =
        """
        CALL {
          MATCH (p:Politician {id: $id})<-[:TO_RECIPIENT]-(:Donation)<-[:FROM_DONOR]-(donor:Donor)
          RETURN 'donor' AS relType, coalesce(donor.entityType, 'DONOR') AS category,
                 donor.id AS counterpartId
          UNION
          MATCH (p:Politician {id: $id})-[:AFFILIATED_WITH]->(party:PoliticalParty)
          RETURN 'party' AS relType, 'POLITICAL_PARTY' AS category, party.id AS counterpartId
          UNION
          MATCH (p:Politician {id: $id})-[:FAMILY_TIE]-(other)
          RETURN 'family' AS relType, coalesce(other.entityType, 'INDIVIDUAL') AS category,
                 other.id AS counterpartId
        }
        RETURN relType, category, count(DISTINCT counterpartId) AS entityCount
        """;
    try (Session session = driver.session()) {
      for (var record : session.run(cypher, Map.of("id", politicianId)).list()) {
        String relType = record.get("relType").asString();
        relationshipCounts.merge(relType, (int) record.get("entityCount").asLong(), Integer::sum);
        if (!record.get("category").isNull()) {
          categories.add(record.get("category").asString());
        }
      }
    }
  }

  private static int scoreOf(PoliticianInfluenceScore score) {
    return score.getCombinedInfluenceScore() == null ? 0 : score.getCombinedInfluenceScore();
  }
}
