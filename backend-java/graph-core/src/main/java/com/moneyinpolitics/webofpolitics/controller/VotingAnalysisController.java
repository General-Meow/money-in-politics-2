package com.moneyinpolitics.webofpolitics.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Voting Analysis Controller - Handles voting records and donor alignment (FR9, FR10)
 */
@RestController
@RequestMapping("/api/voting")
@CrossOrigin(origins = "*")
public class VotingAnalysisController {

    @GetMapping("/records/{politicianId}")
    public ResponseEntity<?> getVotingRecord(@PathVariable String politicianId) {
        // Story 3.1 - Voting Analysis Tools
        return ResponseEntity.ok("{\"status\": \"voting record retrieved\"}");
    }

    @GetMapping("/compare")
    public ResponseEntity<?> compareVotingPatterns(@RequestParam String[] politicianIds,
                                                   @RequestParam(required = false) String issueCategory) {
        // Story 3.1 & 3.3 - Compare Politicians' Votes Across Issues
        return ResponseEntity.ok("{\"status\": \"comparison ready\"}");
    }

    @GetMapping("/alignment/{politicianId}")
    public ResponseEntity<?> getDonorAlignment(@PathVariable String politicianId) {
        // Story 3.2 - Donor Alignment Percentages (80% threshold)
        return ResponseEntity.ok("{\"status\": \"alignment data ready\"}");
    }

    @GetMapping("/influence")
    public ResponseEntity<?> getInfluenceRankings() {
        // Story 3.4 - Calculate and Display Influence Scores
        return ResponseEntity.ok("{\"status\": \"influence scores calculated\"}");
    }
}
