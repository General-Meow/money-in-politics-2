package com.moneyinpolitics.webofpolitics.service.impl;

import static org.assertj.core.api.Assertions.assertThat;

import com.moneyinpolitics.webofpolitics.dto.DonorAlignment;
import com.moneyinpolitics.webofpolitics.dto.VotingComparison;
import com.moneyinpolitics.webofpolitics.dto.VotingRecord;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the Story 3.2 pure computations (FR-10 alignment, FR-21 comparison) against
 * independently computed expected values. No Neo4j, no Spring: the service methods under test take
 * pre-collected rows.
 */
class VotingAlignmentComparisonTest {

  private static final LocalDate D1 = LocalDate.of(2026, 12, 1);
  private static final LocalDate D2 = LocalDate.of(2026, 12, 8);
  private static final LocalDate D3 = LocalDate.of(2026, 12, 15);

  private VotingServiceImpl service() {
    return new VotingServiceImpl(null, null, null);
  }

  private VotingRecord vote(long divisionId, String topic, String outcome, LocalDate date) {
    return new VotingRecord(divisionId, "Division " + divisionId, topic, outcome, date);
  }

  private VotingServiceImpl.AlignmentDonor donor(
      String id, String name, String partyId, String amount) {
    return new VotingServiceImpl.AlignmentDonor(id, name, partyId, new BigDecimal(amount));
  }

  // ---------- FR-10 alignment ----------

  @Test
  void alignmentMatchesDonorPartyMajorityPositions() {
    // MP voted AYE on div 1, NO on div 2. Donor's party (other MPs) says
    // AYE on 1, AYE on 2 -> 1 of 2 shared votes match = 50%.
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(
                    vote(1, "Taxation & Finance", "AYE", D1),
                    vote(2, "Taxation & Finance", "NO", D2)),
                List.of(donor("d-1", "Big Fund", "party-labour", "10000")),
                Map.of("party-labour", Map.of(1L, "AYE", 2L, "AYE")),
                Map.of("party-labour", "Labour"),
                0);

    assertThat(result.isComputable()).isTrue();
    assertThat(result.getOverallAlignmentPercentage()).isEqualTo(50);
    assertThat(result.getDonors()).hasSize(1);
    DonorAlignment.DonorRow row = result.getDonors().get(0);
    assertThat(row.getAlignmentPercentage()).isEqualTo(50);
    assertThat(row.getSharedVotes()).isEqualTo(2);
    assertThat(row.getMatchedVotes()).isEqualTo(1);
    assertThat(row.getPartyName()).isEqualTo("Labour");
    assertThat(row.isNoRecordedPosition()).isFalse();
  }

  @Test
  void absentMpVotesAreNotShared() {
    // ABSENT is not a position to align: only div 1 (AYE) is shared.
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(vote(1, "Health", "AYE", D1), vote(2, "Health", "ABSENT", D2)),
                List.of(donor("d-1", "Big Fund", "party-labour", "10000")),
                Map.of("party-labour", Map.of(1L, "AYE", 2L, "AYE")),
                Map.of("party-labour", "Labour"),
                0);

    DonorAlignment.DonorRow row = result.getDonors().get(0);
    assertThat(row.getSharedVotes()).isEqualTo(1);
    assertThat(row.getAlignmentPercentage()).isEqualTo(100);
  }

  @Test
  void tieOrNoOtherMpVotedYieldsNoRecordedPosition() {
    // Div 3 has no position for the party (tie / no other MP voted): the
    // donor's shared set excludes it; with no shared votes at all the donor
    // is "no recorded position", excluded from the percentage but listed.
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(vote(1, "Health", "AYE", D1), vote(2, "Health", "AYE", D2)),
                List.of(donor("d-1", "Lone Party Donor", "party-snp", "10000")),
                Map.of("party-snp", Map.of()), // party exists but no positions
                Map.of("party-snp", "SNP"),
                0);

    assertThat(result.getOverallAlignmentPercentage()).isNull();
    DonorAlignment.DonorRow row = result.getDonors().get(0);
    assertThat(row.isNoRecordedPosition()).isTrue();
    assertThat(row.getAlignmentPercentage()).isNull();
    assertThat(result.getDonorsWithoutRecordedPosition()).isEqualTo(1);
  }

  @Test
  void unattributedDonorsAreListedAsNoRecordedPosition() {
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(vote(1, "Health", "AYE", D1)),
                List.of(donor("d-1", "Mystery Donor", null, "10000")),
                Map.of(),
                Map.of(),
                0);

    assertThat(result.getDonors().get(0).isNoRecordedPosition()).isTrue();
    assertThat(result.getDonors().get(0).getPartyName()).isNull();
    assertThat(result.getOverallAlignmentPercentage()).isNull();
  }

  @Test
  void breakdownSortsPositionedDonorsDescendingThenNoPositionLast() {
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(vote(1, "Health", "AYE", D1), vote(2, "Health", "NO", D2)),
                List.of(
                    donor("d-low", "Fifty Fund", "party-a", "1000"),
                    donor("d-none", "No Position Ned", "party-b", "2000"),
                    donor("d-high", "Hundred Fund", "party-c", "3000")),
                Map.of(
                    "party-a", Map.of(1L, "AYE", 2L, "AYE"), // 1/2 = 50%
                    "party-c", Map.of(1L, "AYE", 2L, "NO")), // 2/2 = 100%
                Map.of("party-a", "A", "party-b", "B", "party-c", "C"),
                0);

    List<DonorAlignment.DonorRow> rows = result.getDonors();
    assertThat(rows)
        .extracting(DonorAlignment.DonorRow::getDonorId)
        .containsExactly("d-high", "d-low", "d-none");
    assertThat(rows.get(0).getAlignmentPercentage()).isEqualTo(100);
    assertThat(rows.get(1).getAlignmentPercentage()).isEqualTo(50);
    // Overall is weighted by shared votes: (1 + 2) matches / (2 + 2) shared = 75%.
    assertThat(result.getOverallAlignmentPercentage()).isEqualTo(75);
  }

  @Test
  void donationThresholdFilterExcludesSmallerDonors() {
    List<VotingRecord> votes = List.of(vote(1, "Health", "AYE", D1), vote(2, "Health", "AYE", D2));
    Map<String, Map<Long, String>> positions = Map.of("party-a", Map.of(1L, "AYE", 2L, "AYE"));

    DonorAlignment all =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                votes,
                List.of(
                    donor("d-small", "Small Fund", "party-a", "1000"),
                    donor("d-big", "Big Fund", "party-a", "25000")),
                positions,
                Map.of("party-a", "A"),
                0);
    assertThat(all.getDonors()).hasSize(2);

    DonorAlignment major =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                votes,
                List.of(
                    donor("d-small", "Small Fund", "party-a", "1000"),
                    donor("d-big", "Big Fund", "party-a", "25000")),
                positions,
                Map.of("party-a", "A"),
                20000);
    assertThat(major.getDonors()).hasSize(1);
    assertThat(major.getDonors().get(0).getDonorId()).isEqualTo("d-big");
  }

  @Test
  void analysedAndExcludedDivisionCountsReflectCoverage() {
    // 3 divisions; the party has positions for divs 1 and 2 only.
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(
                    vote(1, "Health", "AYE", D1),
                    vote(2, "Health", "NO", D2),
                    vote(3, "Health", "AYE", D3)),
                List.of(donor("d-1", "Big Fund", "party-a", "10000")),
                Map.of("party-a", Map.of(1L, "AYE", 2L, "NO")),
                Map.of("party-a", "A"),
                0);

    assertThat(result.getDivisionsAnalysed()).isEqualTo(2);
    assertThat(result.getDivisionsExcluded()).isEqualTo(1);
    assertThat(result.getExclusionReason()).isNotBlank();
    // Period covers the analysed divisions (D1..D2), not the excluded one.
    assertThat(result.getPeriodStart()).isEqualTo(D1);
    assertThat(result.getPeriodEnd()).isEqualTo(D2);
  }

  @Test
  void topicAlignmentDrivesHighAlignmentBanners() {
    // Topic "Health": 2/2 match = 100% (high). Topic "Taxation": 0/2 = 0%.
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(
                    vote(1, "Health", "AYE", D1),
                    vote(2, "Health", "NO", D2),
                    vote(3, "Taxation & Finance", "AYE", D3),
                    vote(4, "Taxation & Finance", "AYE", D3)),
                List.of(donor("d-1", "Big Fund", "party-a", "10000")),
                Map.of("party-a", Map.of(1L, "AYE", 2L, "NO", 3L, "NO", 4L, "NO")),
                Map.of("party-a", "A"),
                0);

    List<DonorAlignment.TopicRow> topics = result.getTopics();
    assertThat(topics).hasSize(2);
    DonorAlignment.TopicRow health =
        topics.stream().filter(t -> t.getTopic().equals("Health")).findFirst().orElseThrow();
    assertThat(health.getAlignmentPercentage()).isEqualTo(100);
    DonorAlignment.TopicRow taxation =
        topics.stream()
            .filter(t -> t.getTopic().equals("Taxation & Finance"))
            .findFirst()
            .orElseThrow();
    assertThat(taxation.getAlignmentPercentage()).isEqualTo(0);
  }

  @Test
  void noVotingDataIsNotComputable() {
    DonorAlignment result =
        service()
            .computeDonorAlignment(
                "mp-1",
                "Test MP",
                List.of(),
                List.of(donor("d-1", "F", "party-a", "1")),
                Map.of(),
                Map.of(),
                0);
    assertThat(result.isComputable()).isFalse();
    assertThat(result.getOverallAlignmentPercentage()).isNull();
  }

  // ---------- FR-21 comparison ----------

  private VotingServiceImpl.ComparedPolitician compared(
      String id, String name, VotingRecord... votes) {
    return new VotingServiceImpl.ComparedPolitician(
        id, name, "Party", "Constituency", List.of(votes));
  }

  @Test
  void matrixRowsCarryOutcomesAndFlagDivergence() {
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(
                    compared(
                        "mp-1", "Ann", vote(1, "Health", "AYE", D1), vote(2, "Health", "NO", D2)),
                    compared(
                        "mp-2", "Bob", vote(1, "Health", "AYE", D1), vote(2, "Health", "AYE", D2))),
                null);

    assertThat(comparison.getRows()).hasSize(2);
    // Newest first.
    assertThat(comparison.getRows().get(0).getDivisionId()).isEqualTo(2);
    VotingComparison.MatrixRow divergent = comparison.getRows().get(0);
    assertThat(divergent.isDivergent()).isTrue();
    assertThat(divergent.getOutcomes()).containsEntry("mp-1", "NO").containsEntry("mp-2", "AYE");
    assertThat(comparison.getRows().get(1).isDivergent()).isFalse();
  }

  @Test
  void rowsOnlyIncludeDivisionsWithAtLeastOneSelectedVote() {
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(
                    compared("mp-1", "Ann", vote(1, "Health", "AYE", D1)),
                    compared("mp-2", "Bob", vote(5, "Health", "AYE", D2))),
                null);
    assertThat(comparison.getRows()).hasSize(2);
    VotingComparison.MatrixRow row =
        comparison.getRows().stream().filter(r -> r.getDivisionId() == 1).findFirst().orElseThrow();
    assertThat(row.getOutcomes()).containsKey("mp-1");
    assertThat(row.getOutcomes()).doesNotContainKey("mp-2");
    // A single vote is not a divergence.
    assertThat(row.isDivergent()).isFalse();
  }

  @Test
  void topicFilterRestrictsRows() {
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(
                    compared(
                        "mp-1",
                        "Ann",
                        vote(1, "Health", "AYE", D1),
                        vote(2, "Taxation & Finance", "AYE", D2)),
                    compared(
                        "mp-2",
                        "Bob",
                        vote(1, "Health", "NO", D1),
                        vote(2, "Taxation & Finance", "NO", D2))),
                "Health");
    assertThat(comparison.getIssueCategory()).isEqualTo("Health");
    assertThat(comparison.getRows()).hasSize(1);
    assertThat(comparison.getRows().get(0).getDivisionId()).isEqualTo(1);
  }

  @Test
  void blocFlagAtSeventyPercentIdentical() {
    // 10 divisions each; identical on 7 -> 70% -> bloc. Differ on 3.
    java.util.List<VotingRecord> votesA = new java.util.ArrayList<>();
    java.util.List<VotingRecord> votesB = new java.util.ArrayList<>();
    for (long div = 1; div <= 10; div++) {
      votesA.add(vote(div, "Health", "AYE", D1));
      votesB.add(vote(div, "Health", div <= 7 ? "AYE" : "NO", D1));
    }
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(
                    new VotingServiceImpl.ComparedPolitician("mp-1", "Ann", "P", "C", votesA),
                    new VotingServiceImpl.ComparedPolitician("mp-2", "Bob", "P", "C", votesB)),
                null);
    assertThat(comparison.getBlocs()).hasSize(1);
    VotingComparison.BlocFlag bloc = comparison.getBlocs().get(0);
    assertThat(bloc.getIdenticalPercentage()).isEqualTo(70.0);
    assertThat(comparison.getOutliers()).isEmpty();
  }

  @Test
  void noBlocBelowSeventyPercent() {
    java.util.List<VotingRecord> votesA = new java.util.ArrayList<>();
    java.util.List<VotingRecord> votesB = new java.util.ArrayList<>();
    for (long div = 1; div <= 10; div++) {
      votesA.add(vote(div, "Health", "AYE", D1));
      votesB.add(vote(div, "Health", div <= 6 ? "AYE" : "NO", D1)); // 60%
    }
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(
                    new VotingServiceImpl.ComparedPolitician("mp-1", "Ann", "P", "C", votesA),
                    new VotingServiceImpl.ComparedPolitician("mp-2", "Bob", "P", "C", votesB)),
                null);
    assertThat(comparison.getBlocs()).isEmpty();
  }

  @Test
  void outlierFlagWhenDifferingFromPeersOnMajorityOfIssues() {
    // Ann agrees with Bob and Carl everywhere; Carl differs from both on
    // 3 of 4 shared divisions (75% > 50%) -> outlier with percentage.
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(
                    compared(
                        "mp-ann",
                        "Ann",
                        vote(1, "Health", "AYE", D1),
                        vote(2, "Health", "AYE", D2),
                        vote(3, "Health", "AYE", D3),
                        vote(4, "Health", "AYE", D3)),
                    compared(
                        "mp-bob",
                        "Bob",
                        vote(1, "Health", "AYE", D1),
                        vote(2, "Health", "AYE", D2),
                        vote(3, "Health", "AYE", D3),
                        vote(4, "Health", "AYE", D3)),
                    compared(
                        "mp-carl",
                        "Carl",
                        vote(1, "Health", "NO", D1),
                        vote(2, "Health", "NO", D2),
                        vote(3, "Health", "NO", D3),
                        vote(4, "Health", "AYE", D3))),
                null);

    // Ann/Bob: 0% differing -> not outliers. Carl: 3/4 = 75% -> outlier.
    assertThat(comparison.getOutliers()).hasSize(1);
    VotingComparison.OutlierFlag outlier = comparison.getOutliers().get(0);
    assertThat(outlier.getPoliticianId()).isEqualTo("mp-carl");
    assertThat(outlier.getDifferingPercentage()).isEqualTo(75.0);
    // Ann and Bob agree on all four divisions -> a Voting Bloc (100%).
    // Carl differs from both (25% identical) -> not in any bloc.
    assertThat(comparison.getBlocs()).hasSize(1);
    VotingComparison.BlocFlag bloc = comparison.getBlocs().get(0);
    assertThat(bloc.getIdenticalPercentage()).isEqualTo(100.0);
    assertThat(List.of(bloc.getPoliticianIdA(), bloc.getPoliticianIdB()))
        .containsExactly("mp-ann", "mp-bob");
  }

  @Test
  void singlePoliticianStillProducesColumnsButNoFlags() {
    VotingComparison comparison =
        service()
            .computeVotingComparison(
                List.of(compared("mp-1", "Ann", vote(1, "Health", "AYE", D1))), null);
    assertThat(comparison.getPoliticians()).hasSize(1);
    assertThat(comparison.getRows()).hasSize(1);
    assertThat(comparison.getBlocs()).isEmpty();
    assertThat(comparison.getOutliers()).isEmpty();
  }
}
