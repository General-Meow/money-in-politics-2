package com.moneyinpolitics.webofpolitics.repository;

import java.util.List;

/**
 * Repository: Voting records for politicians (PostgreSQL)
 */
public interface VotingRecordRepository {
    /**
     * Get all voting records for a politician
     */
    List<VotingRecordEntry> findByPoliticianId(String politicianId);
    
    /**
     * Compare votes across politicians on specific issue
     */
    List<VotingComparisonRow> compareVotes(List<String> politicianIds, String topicCategory);
}

class VotingComparisonRow {
    private String politicianId;
    private String billName;
    private String topicCategory;
    private boolean votedYes;
    private boolean absent;
    private java.time.LocalDate voteDate;
    
    // Getters and setters
}

class VotingRecordEntry {
    private String politicianId;
    private String billName;
    private String topicCategory;
    private boolean votedYes;
    private boolean absent;
    private java.time.LocalDate voteDate;
    
    // Getters and setters
}
