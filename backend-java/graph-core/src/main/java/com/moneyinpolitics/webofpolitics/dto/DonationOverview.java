package com.moneyinpolitics.webofpolitics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO: aggregated donation overview for a politician (FR-2).
 *
 * <p>Covers donations received directly and donations received by parties
 * the politician is affiliated with (party–politician relationship).
 */
public class DonationOverview {
    private BigDecimal totalDonationsReceived = BigDecimal.ZERO;
    private int uniqueDonorCount;
    private LocalDate firstDonationDate;
    private LocalDate lastDonationDate;
    /** Date the register data was fetched during seeding (INV-2 source etiquette). */
    private LocalDate dataFetchedAt;

    public DonationOverview() {}

    public BigDecimal getTotalDonationsReceived() { return totalDonationsReceived; }
    public void setTotalDonationsReceived(BigDecimal total) { this.totalDonationsReceived = total; }
    public int getUniqueDonorCount() { return uniqueDonorCount; }
    public void setUniqueDonorCount(int uniqueDonorCount) { this.uniqueDonorCount = uniqueDonorCount; }
    public LocalDate getFirstDonationDate() { return firstDonationDate; }
    public void setFirstDonationDate(LocalDate first) { this.firstDonationDate = first; }
    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate last) { this.lastDonationDate = last; }
    public LocalDate getDataFetchedAt() { return dataFetchedAt; }
    public void setDataFetchedAt(LocalDate dataFetchedAt) { this.dataFetchedAt = dataFetchedAt; }
}