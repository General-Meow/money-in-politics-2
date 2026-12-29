package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDate;

/**
 * DTO: one division vote by a politician (Story 3.1, FR-9).
 *
 * <p>The Commons Votes API publishes no topic categories; {@code topic} is
 * classified at seed time from the division title (see {@code VoteTopics}).
 * {@code outcome} is one of AYE, NO, ABSENT — the API's two booleans cannot
 * distinguish "No" from "Absent", so the seed stores the resolved outcome.
 */
public class VotingRecord {

    private long divisionId;
    private String title;
    private String topic;
    /** One of AYE, NO, ABSENT. */
    private String outcome;
    private LocalDate voteDate;

    public VotingRecord() {}

    public VotingRecord(long divisionId, String title, String topic, String outcome, LocalDate voteDate) {
        this.divisionId = divisionId;
        this.title = title;
        this.topic = topic;
        this.outcome = outcome;
        this.voteDate = voteDate;
    }

    public long getDivisionId() { return divisionId; }
    public void setDivisionId(long divisionId) { this.divisionId = divisionId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public LocalDate getVoteDate() { return voteDate; }
    public void setVoteDate(LocalDate voteDate) { this.voteDate = voteDate; }
}
