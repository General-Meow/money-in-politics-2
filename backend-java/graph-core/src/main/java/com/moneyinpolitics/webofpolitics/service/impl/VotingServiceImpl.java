package com.moneyinpolitics.webofpolitics.service.impl;

import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.DonorAlignment;
import com.moneyinpolitics.webofpolitics.dto.InfluenceDonorShare;
import com.moneyinpolitics.webofpolitics.dto.InfluenceRelationshipCount;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.dto.VotingComparison;
import com.moneyinpolitics.webofpolitics.dto.VotingRecord;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.repository.DonationRepository;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import com.moneyinpolitics.webofpolitics.service.VotingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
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

  // ---- Story 3.2 (FR-10 / FR-21): donor alignment + comparison ------------

  /** All-donors window for alignment: the seed holds a few hundred donors at most. */
  static final int ALL_DONORS_LIMIT = 1000;

  /** FR-21 selection bounds: at least 2 politicians to compare, at most 5. */
  static final int MIN_COMPARISON_POLITICIANS = 2;

  static final int MAX_COMPARISON_POLITICIANS = 5;

  /** Collected inputs for the pure alignment assembly. */
  private record AlignmentData(
      String politicianName,
      List<VotingRecord> votes,
      List<AlignmentDonor> donors,
      Map<String, Map<Long, String>> partyPositions,
      Map<String, String> partyNames) {}

  @Override
  public DonorAlignment getDonorAlignment(String politicianId, double minDonationAmount) {
    PoliticianSummary summary = requirePolitician(politicianId);
    AlignmentData data = collectAlignmentData(politicianId, summary.getName());
    return computeDonorAlignment(
        politicianId,
        data.politicianName(),
        data.votes(),
        data.donors(),
        data.partyPositions(),
        data.partyNames(),
        minDonationAmount);
  }

  /**
   * Gathers everything the alignment computation needs: the politician's votes, their donors with
   * party attribution, and the party positions from the parties' OTHER seeded MPs.
   */
  private AlignmentData collectAlignmentData(String politicianId, String politicianName) {
    List<TopDonor> donors =
        donationRepository.getTopDonorsForPolitician(politicianId, ALL_DONORS_LIMIT);

    // Party attribution: the party a donor gave to. A donor who gave to more
    // than one party has no resolvable single attribution (John's ruling:
    // unresolvable attribution -> "no recorded position").
    Map<String, String> attribution = new HashMap<>();
    try (Session session = driver.session()) {
      for (var record :
          session
              .run(
                  """
                  MATCH (d:Donor)-[:FROM_DONOR]->(:Donation)-[:TO_RECIPIENT]->(p:PoliticalParty)
                  RETURN d.id AS donorId, collect(DISTINCT p.id) AS partyIds
                  """)
              .list()) {
        List<String> partyIds = record.get("partyIds").asList(Value::asString);
        if (partyIds.size() == 1) {
          attribution.put(record.get("donorId").asString(), partyIds.get(0));
        }
      }
    }

    List<AlignmentDonor> alignmentDonors = new ArrayList<>();
    Set<String> involvedParties = new TreeSet<>();
    for (TopDonor donor : donors) {
      String partyId = attribution.get(donor.getDonorId());
      alignmentDonors.add(
          new AlignmentDonor(
              donor.getDonorId(), donor.getDonorName(), partyId, donor.getTotalAmount()));
      if (partyId != null) {
        involvedParties.add(partyId);
      }
    }

    // Party positions: strict majority (more Ayes than Noes among those who
    // voted) of the party's OTHER seeded MPs — the politician in question is
    // excluded so a party with a single seeded MP yields no positions at all
    // (the SNP case in the ACs). Ties yield nothing.
    Map<String, Map<Long, String>> partyPositions = new HashMap<>();
    Map<String, String> partyNames = new HashMap<>();
    try (Session session = driver.session()) {
      for (var record :
          session.run("MATCH (p:PoliticalParty) RETURN p.id AS id, p.name AS name").list()) {
        partyNames.put(record.get("id").asString(), record.get("name").asString());
      }
      for (String partyId : involvedParties) {
        Map<Long, String> positions = new HashMap<>();
        var result =
            session.run(
                """
                MATCH (other:Politician)-[:AFFILIATED_WITH]->(:PoliticalParty {id: $partyId})
                WHERE other.id <> $politicianId
                MATCH (other)-[:VOTED_IN]->(v:Vote)
                WHERE v.outcome IN ['AYE', 'NO']
                WITH v.divisionId AS divisionId,
                     sum(CASE WHEN v.outcome = 'AYE' THEN 1 ELSE 0 END) AS ayes,
                     count(*) AS voters
                WITH divisionId, ayes, voters - ayes AS noes
                WHERE ayes <> noes
                RETURN divisionId, CASE WHEN ayes > noes THEN 'AYE' ELSE 'NO' END AS position
                """,
                Map.of("partyId", partyId, "politicianId", politicianId));
        while (result.hasNext()) {
          var rec = result.next();
          positions.put(rec.get("divisionId").asLong(), rec.get("position").asString());
        }
        partyPositions.put(partyId, positions);
      }
    }

    List<VotingRecord> votes = fetchVoteRecords(politicianId);
    return new AlignmentData(politicianName, votes, alignmentDonors, partyPositions, partyNames);
  }

  @Override
  public VotingComparison getVotingComparison(List<String> politicianIds, String topicFilter) {
    // Blank entries (e.g. an empty request parameter) do not count as a
    // selection.
    List<String> selected =
        politicianIds == null
            ? List.of()
            : politicianIds.stream().filter(id -> id != null && !id.isBlank()).toList();
    if (selected.isEmpty()) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Select at least " + MIN_COMPARISON_POLITICIANS + " politicians to compare");
    }
    if (selected.size() > MAX_COMPARISON_POLITICIANS) {
      throw new ResponseStatusException(
          HttpStatus.BAD_REQUEST,
          "Compare at most " + MAX_COMPARISON_POLITICIANS + " politicians at a time");
    }
    List<ComparedPolitician> politicians = new ArrayList<>();
    for (String politicianId : selected) {
      PoliticianSummary summary = requirePolitician(politicianId);
      politicians.add(
          new ComparedPolitician(
              politicianId,
              summary.getName(),
              summary.getParty(),
              summary.getConstituency(),
              fetchVoteRecords(politicianId)));
    }
    return computeVotingComparison(politicians, topicFilter);
  }

  /**
   * A politician's seeded votes, newest first — the rows the alignment and comparison computations
   * consume.
   */
  private List<VotingRecord> fetchVoteRecords(String politicianId) {
    List<VotingRecord> records = new ArrayList<>();
    try (Session session = driver.session()) {
      var result =
          session.run(
              """
              MATCH (p:Politician {id: $id})-[:VOTED_IN]->(v:Vote)
              RETURN v.divisionId AS divisionId, v.title AS title, v.topic AS topic,
                     v.outcome AS outcome, v.voteDate AS voteDate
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
      }
    }
    return records;
  }

  private PoliticianSummary requirePolitician(String politicianId) {
    PoliticianSummary summary = politicianRepository.findById(politicianId);
    if (summary == null) {
      throw new ResponseStatusException(
          HttpStatus.NOT_FOUND, "Politician not found: " + politicianId);
    }
    return summary;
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

  // ---- Story 3.2 (FR-10 / FR-21): alignment + comparison ------------------

  /** One analysed donor and its resolvable party attribution (null = unattributed). */
  record AlignmentDonor(String donorId, String donorName, String partyId, BigDecimal totalAmount) {}

  /** One selected politician for the comparison matrix, with their seeded votes. */
  record ComparedPolitician(
      String id, String name, String party, String constituency, List<VotingRecord> votes) {}

  /**
   * Pure alignment assembly (no I/O). A donor's position on a division comes from {@code
   * partyPositions}: party id → (division id → strict-majority AYE/NO outcome of that party's OTHER
   * seeded MPs, ties/non-votes absent). Only the MP's AYE/NO votes can be shared; ABSENT is not a
   * position.
   */
  DonorAlignment computeDonorAlignment(
      String politicianId,
      String politicianName,
      List<VotingRecord> votes,
      List<AlignmentDonor> donors,
      Map<String, Map<Long, String>> partyPositions,
      Map<String, String> partyNames,
      double minDonationAmount) {
    DonorAlignment result = new DonorAlignment();
    result.setPoliticianId(politicianId);
    result.setPoliticianName(politicianName);
    result.setDonors(List.of());
    result.setTopics(List.of());
    if (votes == null || votes.isEmpty()) {
      result.setComputable(false);
      result.setExclusionReason("No voting data for this politician.");
      return result;
    }
    result.setComputable(true);

    List<AlignmentDonor> included = new ArrayList<>();
    for (AlignmentDonor donor : donors) {
      double amount = donor.totalAmount() == null ? 0.0 : donor.totalAmount().doubleValue();
      if (amount >= minDonationAmount) {
        included.add(donor);
      }
    }

    // Per-donor alignment against their attributed party's positions.
    List<DonorAlignment.DonorRow> positioned = new ArrayList<>();
    List<DonorAlignment.DonorRow> unpositioned = new ArrayList<>();
    int totalShared = 0;
    int totalMatched = 0;
    Set<Long> analysedDivisions = new TreeSet<>();
    Map<String, int[]> topicTally = new TreeMap<>(); // topic -> [shared, matched]

    for (AlignmentDonor donor : included) {
      Map<Long, String> positions =
          donor.partyId() == null
              ? Map.of()
              : partyPositions.getOrDefault(donor.partyId(), Map.of());
      int shared = 0;
      int matched = 0;
      for (VotingRecord vote : votes) {
        String position = positions.get(vote.getDivisionId());
        if (position == null) {
          continue;
        }
        analysedDivisions.add(vote.getDivisionId());
        String outcome = vote.getOutcome();
        if (!"AYE".equals(outcome) && !"NO".equals(outcome)) {
          // ABSENT: nothing to align.
          continue;
        }
        shared++;
        if (position.equals(outcome)) {
          matched++;
          if (vote.getTopic() != null) {
            topicTally.computeIfAbsent(vote.getTopic(), t -> new int[2])[1]++;
          }
        }
        if (vote.getTopic() != null) {
          topicTally.computeIfAbsent(vote.getTopic(), t -> new int[2])[0]++;
        }
      }

      DonorAlignment.DonorRow row = new DonorAlignment.DonorRow();
      row.setDonorId(donor.donorId());
      row.setDonorName(donor.donorName());
      row.setPartyName(donor.partyId() == null ? null : partyNames.get(donor.partyId()));
      row.setTotalAmount(donor.totalAmount());
      if (shared == 0) {
        // Unattributed, or the party had no recorded position on any shared
        // division (no other seeded MP voted, or votes tied): honest label,
        // excluded from the percentage, still listed.
        row.setNoRecordedPosition(true);
        unpositioned.add(row);
      } else {
        row.setSharedVotes(shared);
        row.setMatchedVotes(matched);
        row.setAlignmentPercentage((int) Math.round(matched * 100.0 / shared));
        totalShared += shared;
        totalMatched += matched;
        positioned.add(row);
      }
    }

    positioned.sort(
        Comparator.comparingInt(DonorAlignment.DonorRow::getAlignmentPercentage)
            .reversed()
            .thenComparing(
                DonorAlignment.DonorRow::getDonorName,
                Comparator.nullsLast(Comparator.naturalOrder())));
    unpositioned.sort(
        Comparator.comparing(
            DonorAlignment.DonorRow::getDonorName,
            Comparator.nullsLast(Comparator.naturalOrder())));
    List<DonorAlignment.DonorRow> allRows = new ArrayList<>(positioned);
    allRows.addAll(unpositioned);
    result.setDonors(allRows);
    result.setDonorsWithoutRecordedPosition(unpositioned.size());
    result.setOverallAlignmentPercentage(
        totalShared == 0 ? null : (int) Math.round(totalMatched * 100.0 / totalShared));

    // Honest coverage: analysed vs excluded divisions with the reason.
    int analysed = analysedDivisions.size();
    result.setDivisionsAnalysed(analysed);
    result.setDivisionsExcluded(votes.size() - analysed);
    result.setExclusionReason(
        "No other seeded MP of any analysed donor's attributed party voted on these divisions, "
            + "or their votes tied.");

    LocalDate start = null;
    LocalDate end = null;
    for (VotingRecord vote : votes) {
      if (!analysedDivisions.contains(vote.getDivisionId()) || vote.getVoteDate() == null) {
        continue;
      }
      if (start == null || vote.getVoteDate().isBefore(start)) {
        start = vote.getVoteDate();
      }
      if (end == null || vote.getVoteDate().isAfter(end)) {
        end = vote.getVoteDate();
      }
    }
    result.setPeriodStart(start);
    result.setPeriodEnd(end);

    // Per-topic alignment — only topics with at least one shared vote; the
    // 80%+ banner keys off these.
    List<DonorAlignment.TopicRow> topicRows = new ArrayList<>();
    for (Map.Entry<String, int[]> entry : topicTally.entrySet()) {
      int[] tally = entry.getValue();
      if (tally[0] == 0) {
        continue;
      }
      DonorAlignment.TopicRow topicRow = new DonorAlignment.TopicRow();
      topicRow.setTopic(entry.getKey());
      topicRow.setSharedVotes(tally[0]);
      topicRow.setAlignmentPercentage((int) Math.round(tally[1] * 100.0 / tally[0]));
      topicRows.add(topicRow);
    }
    result.setTopics(topicRows);
    return result;
  }

  /**
   * Pure comparison assembly (no I/O): union of divisions across the selected politicians
   * (topic-filtered), newest first, with divergence highlighting, Voting Bloc pairs (≥70%
   * identical) and outlier flags (>50% of shared issues differing from peers).
   */
  VotingComparison computeVotingComparison(
      List<ComparedPolitician> politicians, String topicFilter) {
    VotingComparison comparison = new VotingComparison();
    List<VotingComparison.PoliticianColumn> columns = new ArrayList<>();
    for (ComparedPolitician politician : politicians) {
      columns.add(
          new VotingComparison.PoliticianColumn(
              politician.id(), politician.name(), politician.party(), politician.constituency()));
    }
    comparison.setPoliticians(columns);
    comparison.setIssueCategory(topicFilter);

    // Union of divisions, keyed by division id.
    Map<Long, VotingComparison.MatrixRow> rowsByDivision = new LinkedHashMap<>();
    Map<String, Map<Long, String>> outcomesByPolitician = new LinkedHashMap<>();
    for (ComparedPolitician politician : politicians) {
      Map<Long, String> outcomes = new LinkedHashMap<>();
      outcomesByPolitician.put(politician.id(), outcomes);
      for (VotingRecord vote : politician.votes()) {
        if (topicFilter != null && !topicFilter.equals(vote.getTopic())) {
          continue;
        }
        VotingComparison.MatrixRow row =
            rowsByDivision.computeIfAbsent(
                vote.getDivisionId(),
                divisionId -> {
                  VotingComparison.MatrixRow fresh = new VotingComparison.MatrixRow();
                  fresh.setDivisionId(divisionId);
                  fresh.setTitle(vote.getTitle());
                  fresh.setTopic(vote.getTopic());
                  fresh.setVoteDate(vote.getVoteDate());
                  fresh.setOutcomes(new LinkedHashMap<>());
                  return fresh;
                });
        row.getOutcomes().put(politician.id(), vote.getOutcome());
        outcomes.put(vote.getDivisionId(), vote.getOutcome());
      }
    }

    List<VotingComparison.MatrixRow> rows = new ArrayList<>(rowsByDivision.values());
    rows.sort(
        Comparator.comparing(
                VotingComparison.MatrixRow::getVoteDate,
                Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(
                Comparator.comparingLong(VotingComparison.MatrixRow::getDivisionId).reversed()));
    for (VotingComparison.MatrixRow row : rows) {
      Set<String> distinct = new TreeSet<>(row.getOutcomes().values());
      row.setDivergent(row.getOutcomes().size() >= 2 && distinct.size() > 1);
    }
    comparison.setRows(rows);

    // Voting Bloc pairs: ≥70% identical votes on divisions both voted on.
    List<VotingComparison.BlocFlag> blocs = new ArrayList<>();
    for (int i = 0; i < politicians.size(); i++) {
      for (int j = i + 1; j < politicians.size(); j++) {
        Map<Long, String> a = outcomesByPolitician.get(politicians.get(i).id());
        Map<Long, String> b = outcomesByPolitician.get(politicians.get(j).id());
        int both = 0;
        int identical = 0;
        for (Map.Entry<Long, String> entry : a.entrySet()) {
          String other = b.get(entry.getKey());
          if (other != null) {
            both++;
            if (other.equals(entry.getValue())) {
              identical++;
            }
          }
        }
        if (both > 0 && identical * 100.0 / both >= 70.0) {
          VotingComparison.BlocFlag flag = new VotingComparison.BlocFlag();
          flag.setPoliticianIdA(politicians.get(i).id());
          flag.setPoliticianNameA(politicians.get(i).name());
          flag.setPoliticianIdB(politicians.get(j).id());
          flag.setPoliticianNameB(politicians.get(j).name());
          flag.setIdenticalPercentage(Math.round(identical * 1000.0 / both) / 10.0);
          blocs.add(flag);
        }
      }
    }
    comparison.setBlocs(blocs);

    // Outliers: >50% of shared-issue votes differing from peers.
    List<VotingComparison.OutlierFlag> outliers = new ArrayList<>();
    for (ComparedPolitician politician : politicians) {
      Map<Long, String> mine = outcomesByPolitician.get(politician.id());
      int shared = 0;
      int differing = 0;
      for (ComparedPolitician peer : politicians) {
        if (peer.id().equals(politician.id())) {
          continue;
        }
        Map<Long, String> peers = outcomesByPolitician.get(peer.id());
        for (Map.Entry<Long, String> entry : mine.entrySet()) {
          String peerOutcome = peers.get(entry.getKey());
          if (peerOutcome != null) {
            shared++;
            if (!peerOutcome.equals(entry.getValue())) {
              differing++;
            }
          }
        }
      }
      if (shared > 0 && differing * 100.0 / shared > 50.0) {
        VotingComparison.OutlierFlag flag = new VotingComparison.OutlierFlag();
        flag.setPoliticianId(politician.id());
        flag.setPoliticianName(politician.name());
        flag.setDifferingPercentage(Math.round(differing * 1000.0 / shared) / 10.0);
        outliers.add(flag);
      }
    }
    comparison.setOutliers(outliers);
    return comparison;
  }
}
