package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.DonorAlignment;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.VotingComparison;
import com.moneyinpolitics.webofpolitics.dto.VotingRecord;

import java.util.List;

/**
 * Voting Service - Business logic for voting analysis and donor alignment (Epic 3)
 */
public interface VotingService {

    /**
     * Get politician's voting record with issue/topic filtering
     * @param politicianId Politician ID
     * @return List of voting records with metadata
     */
    List<VotingRecord> getVotingRecord(String politicianId);

    /**
     * Compare voting patterns across politicians on specific issues
     * @param politicianIds IDs of politicians to compare
     * @param issueCategory Issue/topic category (optional)
     * @return Comparison data matrix
     */
    VotingComparison comparePatterns(List<String> politicianIds, String issueCategory);

    /**
     * Calculate donor alignment percentages for a politician
     * @param politicianId Politician ID
     * @return Donor alignment metrics (Story 3.2)
     */
    DonorAlignment getDonorAlignment(String politicianId);

    /**
     * Get influence score rankings for all politicians
     * @return List of politicians with influence scores
     */
    List<PoliticianInfluenceScore> getInfluenceRankings();
}
