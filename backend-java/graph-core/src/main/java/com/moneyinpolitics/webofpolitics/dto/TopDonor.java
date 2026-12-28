package com.moneyinpolitics.webofpolitics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO: a donor aggregated across their donations to one politician
 * (directly or via an affiliated party), used for the Top Donors list (FR-2).
 */
public class TopDonor {
    private String donorId;
    private String donorName;
    /** Mapped {@code EntityType} name: COMPANY, INDIVIDUAL, POLITICAL_PARTY or DONOR. */
    private String entityType;
    /** Raw Electoral Commission DonorStatus (e.g. "Company", "Trade Union") for badge display. */
    private String donorStatus;
    private BigDecimal totalAmount;
    private int donationCount;
    /** Date of this donor's most recent donation to the politician. */
    private LocalDate lastDonationDate;

    public TopDonor() {}

    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }
    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getDonorStatus() { return donorStatus; }
    public void setDonorStatus(String donorStatus) { this.donorStatus = donorStatus; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public int getDonationCount() { return donationCount; }
    public void setDonationCount(int donationCount) { this.donationCount = donationCount; }
    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }
}