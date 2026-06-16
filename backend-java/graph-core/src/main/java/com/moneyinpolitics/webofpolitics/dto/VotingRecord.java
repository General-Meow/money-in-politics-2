package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: Voting record with issue/topic categorization (Epic 3)
 */
public class VotingRecord {
    private String billName;
    private String actShortDescription;
    private String topicCategory;
    private boolean votedYes;
    private boolean votedAbsent;
    private java.time.LocalDate voteDate;
    
    // Getters and setters
    
    public VotingRecord() {}
}
