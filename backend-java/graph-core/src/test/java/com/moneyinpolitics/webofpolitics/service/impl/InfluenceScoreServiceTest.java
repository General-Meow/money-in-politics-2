package com.moneyinpolitics.webofpolitics.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.when;

import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.repository.DonationRepository;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Unit tests for the Story 3.3 influence scoring (FR-13): the concentration and diversity formulas
 * against independently computed expected values, the insufficient-data failure case, and the
 * ranked-list ordering.
 *
 * <p>The Neo4j driver is not mocked (Mockito cannot on this JDK); the pure assembly and sort
 * methods under test never touch it, and the driver-less constructor is exactly what the 404 path
 * exercises.
 */
@ExtendWith(MockitoExtension.class)
class InfluenceScoreServiceTest {

  @Mock PoliticianRepository politicianRepository;
  @Mock DonationRepository donationRepository;

  VotingServiceImpl service;

  @BeforeEach
  void setUp() {
    // Built per-test: field initialisers would run before Mockito injects
    // the @Mock fields.
    service = new VotingServiceImpl(politicianRepository, donationRepository, null);
  }

  private PoliticianSummary summary(String id, String name) {
    return new PoliticianSummary(
        id, name, "Member of Parliament", "Testwick", "Labour", "Westminster");
  }

  private DonationOverview overview(String total, int uniqueDonors) {
    DonationOverview overview = new DonationOverview();
    overview.setTotalDonationsReceived(new BigDecimal(total));
    overview.setUniqueDonorCount(uniqueDonors);
    return overview;
  }

  private TopDonor donor(String id, String name, String entityType, String amount) {
    TopDonor donor = new TopDonor();
    donor.setDonorId(id);
    donor.setDonorName(name);
    donor.setEntityType(entityType);
    donor.setTotalAmount(new BigDecimal(amount));
    return donor;
  }

  private Map<String, Integer> counts(Object... pairs) {
    Map<String, Integer> map = new LinkedHashMap<>();
    for (int i = 0; i < pairs.length; i += 2) {
      map.put((String) pairs[i], (Integer) pairs[i + 1]);
    }
    return map;
  }

  @Test
  void concentrationIsTopDonorShareOfTotal() {
    // Independent expectation: 700 / 1000 = 70%.
    PoliticianInfluenceScore score =
        service.assembleInfluenceScore(
            summary("mp-1", "A"),
            overview("1000", 4),
            List.of(donor("d1", "D1", "COMPANY", "700")),
            counts("donor", 4, "party", 1),
            Set.of("COMPANY", "POLITICAL_PARTY"));

    assertThat(score.getDonorConcentrationScore()).isEqualTo(70);
    // Diversity: 2 relationship types * 20 + 2 categories * 10 = 60.
    assertThat(score.getConnectionDiversityScore()).isEqualTo(60);
    // Combined: mean of the two sub-scores.
    assertThat(score.getCombinedInfluenceScore()).isEqualTo(65);
    assertThat(score.isInsufficientData()).isFalse();
  }

  @Test
  void concentrationRoundsToWholePercent() {
    // 1 / 3 = 33.33...% -> 33 (not 34, not 33.3).
    PoliticianInfluenceScore score =
        service.assembleInfluenceScore(
            summary("mp-1", "A"),
            overview("3", 1),
            List.of(donor("d1", "D1", "INDIVIDUAL", "1")),
            counts("donor", 1, "party", 1),
            Set.of("INDIVIDUAL", "POLITICAL_PARTY"));
    assertThat(score.getDonorConcentrationScore()).isEqualTo(33);
  }

  @Test
  void diversityCapsAt100() {
    // 3 types * 20 + 6 categories * 10 = 120 -> capped at 100.
    PoliticianInfluenceScore score =
        service.assembleInfluenceScore(
            summary("mp-1", "A"),
            overview("1000", 10),
            List.of(donor("d1", "D1", "COMPANY", "1000")),
            counts("donor", 5, "party", 1, "family", 2),
            Set.of(
                "COMPANY",
                "INDIVIDUAL",
                "POLITICAL_PARTY",
                "LOBBYING_FIRM",
                "THOUGHT_TANK",
                "DONOR"));
    assertThat(score.getConnectionDiversityScore()).isEqualTo(100);
  }

  @Test
  void noDonationsIsInsufficientDataNotMisleadingScore() {
    PoliticianInfluenceScore score =
        service.assembleInfluenceScore(
            summary("mp-1", "A"),
            overview("0", 0),
            List.of(),
            counts("party", 1),
            Set.of("POLITICAL_PARTY"));
    assertThat(score.isInsufficientData()).isTrue();
    assertThat(score.getDonorConcentrationScore()).isNull();
    assertThat(score.getConnectionDiversityScore()).isNull();
    assertThat(score.getCombinedInfluenceScore()).isNull();
  }

  @Test
  void donationsWithoutAnyConnectionIsInsufficientData() {
    // Donations recorded but no graph edges at all (e.g. orphaned data):
    // the failure case is "no donations OR no connections".
    PoliticianInfluenceScore score =
        service.assembleInfluenceScore(
            summary("mp-1", "A"),
            overview("500", 2),
            List.of(donor("d1", "D1", "COMPANY", "500")),
            Map.of(),
            Set.of());
    assertThat(score.isInsufficientData()).isTrue();
    assertThat(score.getCombinedInfluenceScore()).isNull();
  }

  @Test
  void breakdownListsTopDonorsWithPercentages() {
    PoliticianInfluenceScore score =
        service.assembleInfluenceScore(
            summary("mp-1", "A"),
            overview("1000", 3),
            List.of(
                donor("d1", "Big Fund", "COMPANY", "600"),
                donor("d2", "Union", "INDIVIDUAL", "400")),
            counts("donor", 2, "party", 1),
            Set.of("COMPANY", "INDIVIDUAL", "POLITICAL_PARTY"));
    assertThat(score.getTopDonors()).hasSize(2);
    assertThat(score.getTopDonors().get(0).getDonorName()).isEqualTo("Big Fund");
    assertThat(score.getTopDonors().get(0).getPercentage()).isEqualTo(60.0);
    assertThat(score.getTopDonors().get(1).getPercentage()).isEqualTo(40.0);
    assertThat(score.getRelationshipTypeCounts())
        .extracting("relationshipType", "count")
        .contains(tuple("donor", 2), tuple("party", 1));
  }

  @Test
  void rankingsSortDescendingWithInsufficientDataLast() {
    PoliticianInfluenceScore high = scored("mp-h", "Zed", 90);
    PoliticianInfluenceScore mid = scored("mp-m", "Ann", 50);
    PoliticianInfluenceScore low = scored("mp-l", "Bob", 10);
    PoliticianInfluenceScore noData = new PoliticianInfluenceScore();
    noData.setId("mp-n");
    noData.setName("Aaa");
    noData.setInsufficientData(true);

    List<PoliticianInfluenceScore> ranked = new ArrayList<>(List.of(noData, low, high, mid));
    VotingServiceImpl.sortInfluenceRankings(ranked);

    assertThat(ranked)
        .extracting(PoliticianInfluenceScore::getId)
        .containsExactly("mp-h", "mp-m", "mp-l", "mp-n");
  }

  @Test
  void rankingsTieBreakOnName() {
    PoliticianInfluenceScore a = scored("mp-a", "Beta", 60);
    PoliticianInfluenceScore b = scored("mp-b", "Alpha", 60);
    List<PoliticianInfluenceScore> ranked = new ArrayList<>(List.of(a, b));
    VotingServiceImpl.sortInfluenceRankings(ranked);
    assertThat(ranked)
        .extracting(PoliticianInfluenceScore::getName)
        .containsExactly("Alpha", "Beta");
  }

  @Test
  void unknownPoliticianIs404() {
    when(politicianRepository.findById("mp-0000")).thenReturn(null);
    assertThatThrownBy(() -> service.getInfluenceScore("mp-0000"))
        .isInstanceOf(ResponseStatusException.class)
        .satisfies(
            ex ->
                assertThat(((ResponseStatusException) ex).getStatusCode())
                    .isEqualTo(HttpStatus.NOT_FOUND));
  }

  private PoliticianInfluenceScore scored(String id, String name, int combined) {
    PoliticianInfluenceScore score = new PoliticianInfluenceScore();
    score.setId(id);
    score.setName(name);
    score.setCombinedInfluenceScore(combined);
    return score;
  }
}
