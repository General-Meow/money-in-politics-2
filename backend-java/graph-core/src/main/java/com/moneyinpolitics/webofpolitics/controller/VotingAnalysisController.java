package com.moneyinpolitics.webofpolitics.controller;

import com.moneyinpolitics.webofpolitics.dto.DonorAlignment;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.VotingComparison;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.service.VotingService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Voting Analysis Controller — voting records (FR-9), donor alignment and comparison (FR-10/FR-21,
 * Story 3.2) and influence rankings (FR-13).
 *
 * <p>No {@code @CrossOrigin} here: the global CORS config ({@code
 * WebofPoliticsApplication.corsConfigurer}) allows credentials and must not be overridden by a
 * wildcard origin (same fix as the Graph and Politician controllers).
 */
@RestController
@RequestMapping("/api/voting")
public class VotingAnalysisController {

  private final VotingService votingService;

  public VotingAnalysisController(VotingService votingService) {
    this.votingService = votingService;
  }

  /** Story 3.1 — a politician's voting record (FR-9). */
  @GetMapping("/records/{politicianId}")
  public VotingRecordResponse getVotingRecord(@PathVariable String politicianId) {
    return votingService.getVotingRecord(politicianId);
  }

  /** Story 3.2 (FR-21) — side-by-side voting comparison of 2-5 politicians. */
  @GetMapping("/compare")
  public VotingComparison compareVotingPatterns(
      @RequestParam String[] politicianIds, @RequestParam(required = false) String issueCategory) {
    return votingService.getVotingComparison(List.of(politicianIds), issueCategory);
  }

  /**
   * Story 3.2 (FR-10) — donor alignment analysis. {@code minDonationAmount} implements the
   * threshold filter: 0 (All), 5000 (Significant), 20000 (Major).
   */
  @GetMapping("/alignment/{politicianId}")
  public DonorAlignment getDonorAlignment(
      @PathVariable String politicianId,
      @RequestParam(defaultValue = "0") double minDonationAmount) {
    return votingService.getDonorAlignment(politicianId, minDonationAmount);
  }

  /** Story 3.3 (FR-13) — every politician ranked by combined influence score. */
  @GetMapping("/influence")
  public List<PoliticianInfluenceScore> getInfluenceRankings() {
    return votingService.getInfluenceRankings();
  }

  /** Story 3.3 (FR-13) — one politician's influence score with breakdown. */
  @GetMapping("/influence/{politicianId}")
  public PoliticianInfluenceScore getInfluenceScore(@PathVariable String politicianId) {
    return votingService.getInfluenceScore(politicianId);
  }
}
