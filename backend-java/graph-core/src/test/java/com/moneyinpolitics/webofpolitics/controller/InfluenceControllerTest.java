package com.moneyinpolitics.webofpolitics.controller;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.moneyinpolitics.webofpolitics.dto.InfluenceDonorShare;
import com.moneyinpolitics.webofpolitics.dto.InfluenceRelationshipCount;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.service.VotingService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

/**
 * API contract test for the Story 3.3 influence endpoints (FR-13): the rankings list shape the
 * leaderboard consumes (including the insufficient-data case) and the single-politician breakdown
 * shape.
 */
@WebMvcTest(controllers = VotingAnalysisController.class)
@AutoConfigureMockMvc(addFilters = false)
class InfluenceControllerTest {

  @Autowired MockMvc mockMvc;
  @MockBean VotingService votingService;

  private PoliticianInfluenceScore scored() {
    PoliticianInfluenceScore score = new PoliticianInfluenceScore();
    score.setId("mp-4356");
    score.setName("Angela Rayner");
    score.setParty("Labour");
    score.setDonorConcentrationScore(92);
    score.setConnectionDiversityScore(70);
    score.setCombinedInfluenceScore(81);
    InfluenceDonorShare share = new InfluenceDonorShare();
    share.setDonorId("d-1");
    share.setDonorName("Big Fund");
    share.setEntityType("COMPANY");
    share.setPercentage(61.5);
    score.setTopDonors(List.of(share));
    score.setRelationshipTypeCounts(List.of(new InfluenceRelationshipCount("donor", 4)));
    score.setTotalDonationsReceived(12345.67);
    score.setUniqueDonorCount(5);
    return score;
  }

  @Test
  void rankingsReturnScoredPoliticiansWithBreakdown() throws Exception {
    when(votingService.getInfluenceRankings()).thenReturn(List.of(scored()));

    mockMvc
        .perform(get("/api/voting/influence"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].id").value("mp-4356"))
        .andExpect(jsonPath("$[0].donorConcentrationScore").value(92))
        .andExpect(jsonPath("$[0].connectionDiversityScore").value(70))
        .andExpect(jsonPath("$[0].combinedInfluenceScore").value(81))
        .andExpect(jsonPath("$[0].insufficientData").value(false))
        .andExpect(jsonPath("$[0].topDonors[0].donorName").value("Big Fund"))
        .andExpect(jsonPath("$[0].topDonors[0].percentage").value(61.5))
        .andExpect(jsonPath("$[0].relationshipTypeCounts[0].relationshipType").value("donor"));
  }

  @Test
  void rankingsIncludeInsufficientDataEntriesWithoutScores() throws Exception {
    PoliticianInfluenceScore noData = new PoliticianInfluenceScore();
    noData.setId("mp-0001");
    noData.setName("No Data");
    noData.setInsufficientData(true);
    when(votingService.getInfluenceRankings()).thenReturn(List.of(noData));

    mockMvc
        .perform(get("/api/voting/influence"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].insufficientData").value(true))
        // Jackson includes nulls by default: the score keys exist but
        // are null — no misleading number is served.
        .andExpect(jsonPath("$[0].combinedInfluenceScore").value(nullValue()));
  }

  @Test
  void singleScoreReturnsBreakdown() throws Exception {
    when(votingService.getInfluenceScore("mp-4356")).thenReturn(scored());

    mockMvc
        .perform(get("/api/voting/influence/mp-4356"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.combinedInfluenceScore").value(81))
        .andExpect(jsonPath("$.topDonors.length()").value(1));
  }

  @Test
  void unknownPoliticianIs404() throws Exception {
    when(votingService.getInfluenceScore("mp-0000"))
        .thenThrow(
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Politician not found: mp-0000"));

    mockMvc.perform(get("/api/voting/influence/mp-0000")).andExpect(status().isNotFound());
  }
}
