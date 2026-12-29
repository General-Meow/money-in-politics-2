package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * DTO: side-by-side voting comparison of 2-5 politicians (FR-21, Story 3.2).
 *
 * <p>Rows are the divisions on which at least one selected politician has a seeded vote (newest
 * first); {@code outcomes} maps politician id to AYE/NO/ABSENT (absent from the map when that MP
 * has no vote for the division). A row is {@code divergent} when two or more selected politicians
 * have votes and they do not all agree.
 */
public class VotingComparison {

  /** The selected politicians, in selection order. */
  private List<PoliticianColumn> politicians;

  /** Topic filter applied to the rows, null for all topics. */
  private String issueCategory;

  private List<MatrixRow> rows;

  /** Pairs sharing at least 70% identical votes ("Voting Bloc"). */
  private List<BlocFlag> blocs;

  /** Politicians differing from peers on the majority of shared issues. */
  private List<OutlierFlag> outliers;

  public List<PoliticianColumn> getPoliticians() {
    return politicians;
  }

  public void setPoliticians(List<PoliticianColumn> politicians) {
    this.politicians = politicians;
  }

  public String getIssueCategory() {
    return issueCategory;
  }

  public void setIssueCategory(String issueCategory) {
    this.issueCategory = issueCategory;
  }

  public List<MatrixRow> getRows() {
    return rows;
  }

  public void setRows(List<MatrixRow> rows) {
    this.rows = rows;
  }

  public List<BlocFlag> getBlocs() {
    return blocs;
  }

  public void setBlocs(List<BlocFlag> blocs) {
    this.blocs = blocs;
  }

  public List<OutlierFlag> getOutliers() {
    return outliers;
  }

  public void setOutliers(List<OutlierFlag> outliers) {
    this.outliers = outliers;
  }

  /** One comparison column: a selected politician. */
  public static class PoliticianColumn {
    private String id;
    private String name;
    private String party;
    private String constituency;

    public PoliticianColumn() {}

    /** Builds a comparison column from the politician's summary fields. */
    public PoliticianColumn(String id, String name, String party, String constituency) {
      this.id = id;
      this.name = name;
      this.party = party;
      this.constituency = constituency;
    }

    public String getId() {
      return id;
    }

    public void setId(String id) {
      this.id = id;
    }

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }

    public String getParty() {
      return party;
    }

    public void setParty(String party) {
      this.party = party;
    }

    public String getConstituency() {
      return constituency;
    }

    public void setConstituency(String constituency) {
      this.constituency = constituency;
    }
  }

  /** One division row: title plus each selected politician's outcome. */
  public static class MatrixRow {
    private long divisionId;
    private String title;
    private String topic;
    private LocalDate voteDate;

    /** Politician id -> AYE/NO/ABSENT; absent when that MP has no vote here. */
    private Map<String, String> outcomes;

    /** True when two or more selected votes disagree. */
    private boolean divergent;

    public long getDivisionId() {
      return divisionId;
    }

    public void setDivisionId(long divisionId) {
      this.divisionId = divisionId;
    }

    public String getTitle() {
      return title;
    }

    public void setTitle(String title) {
      this.title = title;
    }

    public String getTopic() {
      return topic;
    }

    public void setTopic(String topic) {
      this.topic = topic;
    }

    public LocalDate getVoteDate() {
      return voteDate;
    }

    public void setVoteDate(LocalDate voteDate) {
      this.voteDate = voteDate;
    }

    public Map<String, String> getOutcomes() {
      return outcomes;
    }

    public void setOutcomes(Map<String, String> outcomes) {
      this.outcomes = outcomes;
    }

    public boolean isDivergent() {
      return divergent;
    }

    public void setDivergent(boolean divergent) {
      this.divergent = divergent;
    }
  }

  /** Two politicians sharing 70%+ identical votes. */
  public static class BlocFlag {
    private String politicianIdA;
    private String politicianIdB;
    private String politicianNameA;
    private String politicianNameB;
    private double identicalPercentage;

    public String getPoliticianIdA() {
      return politicianIdA;
    }

    public void setPoliticianIdA(String politicianIdA) {
      this.politicianIdA = politicianIdA;
    }

    public String getPoliticianIdB() {
      return politicianIdB;
    }

    public void setPoliticianIdB(String politicianIdB) {
      this.politicianIdB = politicianIdB;
    }

    public String getPoliticianNameA() {
      return politicianNameA;
    }

    public void setPoliticianNameA(String politicianNameA) {
      this.politicianNameA = politicianNameA;
    }

    public String getPoliticianNameB() {
      return politicianNameB;
    }

    public void setPoliticianNameB(String politicianNameB) {
      this.politicianNameB = politicianNameB;
    }

    public double getIdenticalPercentage() {
      return identicalPercentage;
    }

    public void setIdenticalPercentage(double identicalPercentage) {
      this.identicalPercentage = identicalPercentage;
    }
  }

  /** A politician differing from peers on the majority of shared issues. */
  public static class OutlierFlag {
    private String politicianId;
    private String politicianName;

    /** Share of shared-issue votes differing from peers, 0-100. */
    private double differingPercentage;

    public String getPoliticianId() {
      return politicianId;
    }

    public void setPoliticianId(String politicianId) {
      this.politicianId = politicianId;
    }

    public String getPoliticianName() {
      return politicianName;
    }

    public void setPoliticianName(String politicianName) {
      this.politicianName = politicianName;
    }

    public double getDifferingPercentage() {
      return differingPercentage;
    }

    public void setDifferingPercentage(double differingPercentage) {
      this.differingPercentage = differingPercentage;
    }
  }
}
