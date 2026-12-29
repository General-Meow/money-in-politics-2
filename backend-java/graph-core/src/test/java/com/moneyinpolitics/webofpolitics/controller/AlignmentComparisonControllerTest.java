package com.moneyinpolitics.webofpolitics.controller;

import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.moneyinpolitics.webofpolitics.dto.DonorAlignment;
import com.moneyinpolitics.webofpolitics.dto.VotingComparison;
import com.moneyinpolitics.webofpolitics.service.VotingService;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

/**
 * API contract test for the Story 3.2 endpoints (FR-10 alignment, FR-21 comparison): response
 * shapes, the threshold-filter parameter, and the selection-boundary failures.
 */
@WebMvcTest(controllers = VotingAnalysisController.class)
@AutoConfigureMockMvc(addFilters = false)
class AlignmentComparisonControllerTest {

  @Autowired MockMvc mockMvc;
  @MockBean VotingService votingService;

  private DonorAlignment alignment() {
    DonorAlignment alignment = new DonorAlignment();
    alignment.setPoliticianId("mp-4356");
    alignment.setPoliticianName("Angela Rayner");
    alignment.setComputable(true);
    alignment.setOverallAlignmentPercentage(72);
    alignment.setDivisionsAnalysed(80);
    alignment.setDivisionsExcluded(20);
    alignment.setExclusionReason(
        "No other seeded MP of any analysed donor's attributed party "
            + "voted on these divisions, or their votes tied.");
    alignment.setPeriodStart(LocalDate.of(2026, 6, 1));
    alignment.setPeriodEnd(LocalDate.of(2026, 12, 14));
    alignment.setDonorsWithoutRecordedPosition(3);
    DonorAlignment.DonorRow row = new DonorAlignment.DonorRow();
    row.setDonorId("d-1");
    row.setDonorName("Big Fund");
    row.setPartyName("Labour");
    row.setAlignmentPercentage(85);
    row.setSharedVotes(20);
    row.setMatchedVotes(17);
    alignment.setDonors(List.of(row));
    DonorAlignment.TopicRow topic = new DonorAlignment.TopicRow();
    topic.setTopic("Taxation & Finance");
    topic.setAlignmentPercentage(90);
    topic.setSharedVotes(10);
    alignment.setTopics(List.of(topic));
    return alignment;
  }

  private VotingComparison comparison() {
    VotingComparison comparison = new VotingComparison();
    comparison.setPoliticians(
        List.of(
            new VotingComparison.PoliticianColumn("mp-1", "Ann", "Labour", "A"),
            new VotingComparison.PoliticianColumn("mp-2", "Bob", "Tory", "B")));
    VotingComparison.MatrixRow row = new VotingComparison.MatrixRow();
    row.setDivisionId(2530);
    row.setTitle("Finance Bill");
    row.setTopic("Taxation & Finance");
    row.setVoteDate(LocalDate.of(2026, 12, 14));
    row.setOutcomes(Map.of("mp-1", "AYE", "mp-2", "NO"));
    row.setDivergent(true);
    comparison.setRows(List.of(row));
    VotingComparison.BlocFlag bloc = new VotingComparison.BlocFlag();
    bloc.setPoliticianIdA("mp-1");
    bloc.setPoliticianIdB("mp-2");
    bloc.setIdenticalPercentage(75.0);
    comparison.setBlocs(List.of(bloc));
    return comparison;
  }

  @Test
  void alignmentReturnsProxyAnalysisShape() throws Exception {
    when(votingService.getDonorAlignment(eq("mp-4356"), anyDouble())).thenReturn(alignment());

    mockMvc
        .perform(get("/api/voting/alignment/mp-4356"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.politicianId").value("mp-4356"))
        .andExpect(jsonPath("$.overallAlignmentPercentage").value(72))
        .andExpect(jsonPath("$.divisionsAnalysed").value(80))
        .andExpect(jsonPath("$.divisionsExcluded").value(20))
        .andExpect(jsonPath("$.exclusionReason").isNotEmpty())
        .andExpect(jsonPath("$.donorsWithoutRecordedPosition").value(3))
        .andExpect(jsonPath("$.donors[0].alignmentPercentage").value(85))
        .andExpect(jsonPath("$.donors[0].noRecordedPosition").value(false))
        .andExpect(jsonPath("$.topics[0].alignmentPercentage").value(90));
  }

  @Test
  void alignmentPassesTheDonationThresholdFilter() throws Exception {
    when(votingService.getDonorAlignment("mp-4356", 20000.0)).thenReturn(alignment());

    mockMvc
        .perform(get("/api/voting/alignment/mp-4356").param("minDonationAmount", "20000"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.overallAlignmentPercentage").value(72));
  }

  @Test
  void alignmentUnknownPoliticianIs404() throws Exception {
    when(votingService.getDonorAlignment(eq("mp-0000"), anyDouble()))
        .thenThrow(
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Politician not found: mp-0000"));

    mockMvc.perform(get("/api/voting/alignment/mp-0000")).andExpect(status().isNotFound());
  }

  @Test
  void comparisonReturnsMatrixWithFlags() throws Exception {
    when(votingService.getVotingComparison(List.of("mp-1", "mp-2"), null)).thenReturn(comparison());

    mockMvc
        .perform(get("/api/voting/compare").param("politicianIds", "mp-1", "mp-2"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.politicians.length()").value(2))
        .andExpect(jsonPath("$.rows[0].outcomes.mp-1").value("AYE"))
        .andExpect(jsonPath("$.rows[0].outcomes.mp-2").value("NO"))
        .andExpect(jsonPath("$.rows[0].divergent").value(true))
        .andExpect(jsonPath("$.blocs[0].identicalPercentage").value(75.0));
  }

  @Test
  void comparisonAppliesTopicFilter() throws Exception {
    VotingComparison filtered = comparison();
    filtered.setIssueCategory("Health");
    when(votingService.getVotingComparison(List.of("mp-1", "mp-2"), "Health")).thenReturn(filtered);

    mockMvc
        .perform(
            get("/api/voting/compare")
                .param("politicianIds", "mp-1", "mp-2")
                .param("issueCategory", "Health"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.issueCategory").value("Health"));
  }

  @Test
  void comparisonWithNoSelectionIs400() throws Exception {
    // Spring binds an empty request parameter to an empty array.
    when(votingService.getVotingComparison(eq(List.of()), eq(null)))
        .thenThrow(
            new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Select at least 2 politicians to compare"));

    mockMvc
        .perform(get("/api/voting/compare").param("politicianIds", ""))
        .andExpect(status().isBadRequest());
  }

  @Test
  void comparisonWithMoreThanFiveIs400() throws Exception {
    when(votingService.getVotingComparison(
            eq(List.of("mp-1", "mp-2", "mp-3", "mp-4", "mp-5", "mp-6")), eq(null)))
        .thenThrow(
            new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Compare at most 5 politicians at a time"));

    mockMvc
        .perform(
            get("/api/voting/compare")
                .param("politicianIds", "mp-1", "mp-2", "mp-3", "mp-4", "mp-5", "mp-6"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void comparisonUnknownPoliticianIs404() throws Exception {
    when(votingService.getVotingComparison(List.of("mp-1", "mp-0000"), null))
        .thenThrow(
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Politician not found: mp-0000"));

    mockMvc
        .perform(get("/api/voting/compare").param("politicianIds", "mp-1", "mp-0000"))
        .andExpect(status().isNotFound());
  }
}
