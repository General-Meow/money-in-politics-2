package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * DTO: influence score for one politician (FR-13, Story 3.3).
 *
 * <p>Combined score is the mean of the two sub-scores. When the politician has no donations or no
 * connections there is nothing to score honestly, so {@code insufficientData} is true and the
 * scores are null.
 *
 * <p>Scoring formulas (builder's ruling, within the source's bounds — the source fixes components,
 * ranges and bands, not the arithmetic):
 *
 * <ul>
 *   <li>Donor concentration 0-100 = the top-5 donors' share of total donations, as a percentage
 *       (fewer donors than 5 → all of them). Higher = funding concentrated in a smaller pool.
 *   <li>Connection diversity 0-100 = distinct relationship types × 20 plus distinct entity
 *       categories × 10, capped at 100. Relationship types are donor / party / family edges; entity
 *       categories are the distinct entity types of the connected nodes.
 * </ul>
 */
public class PoliticianInfluenceScore {

  /** Concentration above this triggers the small-donor-pool alert badge. */
  public static final int DONOR_CONCENTRATION_HIGH = 80;

  /** Diversity band boundary used for explanations. */
  public static final int CONNECTION_DIVERSITY_HIGH = 80;

  private String id;
  private String name;
  private String party;
  private String constituency;

  /** Null when {@code insufficientData} is true. */
  private Integer donorConcentrationScore;

  /** Null when {@code insufficientData} is true. */
  private Integer connectionDiversityScore;

  /** Null when {@code insufficientData} is true. */
  private Integer combinedInfluenceScore;

  /** True when the politician has no donations or no connections. */
  private boolean insufficientData;

  /** Top 5 donors with their share of total donations (breakdown). */
  private List<InfluenceDonorShare> topDonors;

  /** Distinct-entity count per relationship type (breakdown). */
  private List<InfluenceRelationshipCount> relationshipTypeCounts;

  /** Total donations received (direct + via affiliated parties), for context. */
  private Double totalDonationsReceived;

  /** Unique donor count, for context. */
  private Integer uniqueDonorCount;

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

  public Integer getDonorConcentrationScore() {
    return donorConcentrationScore;
  }

  public void setDonorConcentrationScore(Integer donorConcentrationScore) {
    this.donorConcentrationScore = donorConcentrationScore;
  }

  public Integer getConnectionDiversityScore() {
    return connectionDiversityScore;
  }

  public void setConnectionDiversityScore(Integer connectionDiversityScore) {
    this.connectionDiversityScore = connectionDiversityScore;
  }

  public Integer getCombinedInfluenceScore() {
    return combinedInfluenceScore;
  }

  public void setCombinedInfluenceScore(Integer combinedInfluenceScore) {
    this.combinedInfluenceScore = combinedInfluenceScore;
  }

  public boolean isInsufficientData() {
    return insufficientData;
  }

  public void setInsufficientData(boolean insufficientData) {
    this.insufficientData = insufficientData;
  }

  public List<InfluenceDonorShare> getTopDonors() {
    return topDonors;
  }

  public void setTopDonors(List<InfluenceDonorShare> topDonors) {
    this.topDonors = topDonors;
  }

  public List<InfluenceRelationshipCount> getRelationshipTypeCounts() {
    return relationshipTypeCounts;
  }

  public void setRelationshipTypeCounts(List<InfluenceRelationshipCount> relationshipTypeCounts) {
    this.relationshipTypeCounts = relationshipTypeCounts;
  }

  public Double getTotalDonationsReceived() {
    return totalDonationsReceived;
  }

  public void setTotalDonationsReceived(Double totalDonationsReceived) {
    this.totalDonationsReceived = totalDonationsReceived;
  }

  public Integer getUniqueDonorCount() {
    return uniqueDonorCount;
  }

  public void setUniqueDonorCount(Integer uniqueDonorCount) {
    this.uniqueDonorCount = uniqueDonorCount;
  }
}
