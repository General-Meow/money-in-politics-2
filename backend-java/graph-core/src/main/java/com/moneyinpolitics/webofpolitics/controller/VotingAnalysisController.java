package com.moneyinpolitics.webofpolitics.controller;

import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.service.VotingService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Voting Analysis Controller — voting records (FR-9), donor alignment (FR-10) and influence
 * rankings (FR-13). The alignment endpoint remains a scaffold until Story 3.2 is built.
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

  @GetMapping("/compare")
  public ResponseEntity<?> compareVotingPatterns(
      @RequestParam String[] politicianIds, @RequestParam(required = false) String issueCategory) {
    // Story 3.2 — Compare Politicians' Votes Across Issues
    return ResponseEntity.ok("{\"status\": \"comparison ready\"}");
  }

  @GetMapping("/alignment/{politicianId}")
  public ResponseEntity<?> getDonorAlignment(@PathVariable String politicianId) {
    // Story 3.2 — Donor Alignment Percentages (80% threshold)
    return ResponseEntity.ok("{\"status\": \"alignment data ready\"}");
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
