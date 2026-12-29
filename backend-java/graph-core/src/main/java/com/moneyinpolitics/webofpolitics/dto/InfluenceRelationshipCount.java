package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: one relationship type's connection count for a politician, used in the influence-score
 * breakdown (FR-13: count of each relationship type).
 */
public class InfluenceRelationshipCount {
  /** Relationship category: "donor", "party" or "family". */
  private String relationshipType;

  /** Number of distinct connected entities of this type. */
  private int count;

  public InfluenceRelationshipCount() {}

  public InfluenceRelationshipCount(String relationshipType, int count) {
    this.relationshipType = relationshipType;
    this.count = count;
  }

  public String getRelationshipType() {
    return relationshipType;
  }

  public void setRelationshipType(String relationshipType) {
    this.relationshipType = relationshipType;
  }

  public int getCount() {
    return count;
  }

  public void setCount(int count) {
    this.count = count;
  }
}
