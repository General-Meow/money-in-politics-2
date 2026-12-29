package com.moneyinpolitics.webofpolitics.dto;

import java.math.BigDecimal;

/**
 * DTO: one top donor's share of a politician's total donations, used in the influence-score
 * breakdown (FR-13: top 5 donors with percentages).
 */
public class InfluenceDonorShare {
  private String donorId;
  private String donorName;

  /** Mapped {@code EntityType} name: COMPANY, INDIVIDUAL, POLITICAL_PARTY or DONOR. */
  private String entityType;

  private BigDecimal totalAmount;

  /** This donor's share of the politician's total donations, 0-100. */
  private double percentage;

  public InfluenceDonorShare() {}

  public String getDonorId() {
    return donorId;
  }

  public void setDonorId(String donorId) {
    this.donorId = donorId;
  }

  public String getDonorName() {
    return donorName;
  }

  public void setDonorName(String donorName) {
    this.donorName = donorName;
  }

  public String getEntityType() {
    return entityType;
  }

  public void setEntityType(String entityType) {
    this.entityType = entityType;
  }

  public BigDecimal getTotalAmount() {
    return totalAmount;
  }

  public void setTotalAmount(BigDecimal totalAmount) {
    this.totalAmount = totalAmount;
  }

  public double getPercentage() {
    return percentage;
  }

  public void setPercentage(double percentage) {
    this.percentage = percentage;
  }
}
