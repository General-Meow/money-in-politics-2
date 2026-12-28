package com.moneyinpolitics.webofpolitics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO: one registered donation received by a politician
 * (directly, or via an affiliated party) — one row of the full donations list (FR-2).
 */
public class DonationRecord {
    /** Electoral Commission reference (ECRef); unique per registered donation. */
    private String donationId;
    private String donorId;
    private String donorName;
    /** Mapped {@code EntityType} name: COMPANY, INDIVIDUAL, POLITICAL_PARTY or DONOR. */
    private String entityType;
    /** Raw Electoral Commission DonorStatus for badge display. */
    private String donorStatus;
    private BigDecimal amount;
    private LocalDate date;
    /** Receiving party's local unit (CLP etc.) when the donation went to a party. */
    private String accountingUnit;
    /** Name of the affiliated party this donation arrived via; null when direct. */
    private String viaParty;
    /** "politician" when the recipient is the politician directly, "party" when via affiliation. */
    private String recipientType;
    /** Source attribution (INV-2): which official register this record came from. */
    private String source;

    public DonationRecord() {}

    public String getDonationId() { return donationId; }
    public void setDonationId(String donationId) { this.donationId = donationId; }
    public String getDonorId() { return donorId; }
    public void setDonorId(String donorId) { this.donorId = donorId; }
    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getDonorStatus() { return donorStatus; }
    public void setDonorStatus(String donorStatus) { this.donorStatus = donorStatus; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getAccountingUnit() { return accountingUnit; }
    public void setAccountingUnit(String accountingUnit) { this.accountingUnit = accountingUnit; }
    public String getViaParty() { return viaParty; }
    public void setViaParty(String viaParty) { this.viaParty = viaParty; }
    public String getRecipientType() { return recipientType; }
    public void setRecipientType(String recipientType) { this.recipientType = recipientType; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}