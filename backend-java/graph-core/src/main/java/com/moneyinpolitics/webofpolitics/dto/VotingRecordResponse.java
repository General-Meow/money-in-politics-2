package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO: a politician's voting record for the detail page (Story 3.1, FR-9).
 *
 * <p>{@code topics} lists the distinct topic categories present (for the
 * filter dropdown); {@code dataFetchedAt} carries the seed fetch date for
 * provenance (INV-2).
 */
public class VotingRecordResponse {

    private String politicianId;
    private String politicianName;
    private List<VotingRecord> records = new ArrayList<>();
    private List<String> topics = new ArrayList<>();
    private int total;
    /** Date the Commons Votes API data was fetched during seeding (provenance, INV-2). */
    private LocalDate dataFetchedAt;

    public VotingRecordResponse() {}

    public String getPoliticianId() { return politicianId; }
    public void setPoliticianId(String politicianId) { this.politicianId = politicianId; }

    public String getPoliticianName() { return politicianName; }
    public void setPoliticianName(String politicianName) { this.politicianName = politicianName; }

    public List<VotingRecord> getRecords() { return records; }
    public void setRecords(List<VotingRecord> records) { this.records = records; }

    public List<String> getTopics() { return topics; }
    public void setTopics(List<String> topics) { this.topics = topics; }

    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }

    public LocalDate getDataFetchedAt() { return dataFetchedAt; }
    public void setDataFetchedAt(LocalDate dataFetchedAt) { this.dataFetchedAt = dataFetchedAt; }
}
