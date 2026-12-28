package com.moneyinpolitics.webofpolitics.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;

/**
 * Model: full politician detail with donation overview (Epic 1, FR-1/FR-2).
 *
 * <p>Flat shape consumed by the detail page: summary block plus donation
 * summary (total, unique donors, date range) and the top-donors list.
 */
public class PoliticianDetail {
    private String id;
    private PoliticianSummary summary;
    private BigDecimal totalDonationsReceived = BigDecimal.ZERO;
    private int uniqueDonorCount;
    private LocalDate firstDonationDate;
    private LocalDate lastDonationDate;
    /** Date the register data was fetched during seeding (INV-2 source etiquette). */
    private LocalDate dataFetchedAt;
    private List<TopDonor> topDonors;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public PoliticianSummary getSummary() { return summary; }
    public void setSummary(PoliticianSummary summary) { this.summary = summary; }
    public BigDecimal getTotalDonationsReceived() { return totalDonationsReceived; }
    public void setTotalDonationsReceived(BigDecimal totalDonationsReceived) { this.totalDonationsReceived = totalDonationsReceived; }
    public int getUniqueDonorCount() { return uniqueDonorCount; }
    public void setUniqueDonorCount(int uniqueDonorCount) { this.uniqueDonorCount = uniqueDonorCount; }
    public LocalDate getFirstDonationDate() { return firstDonationDate; }
    public void setFirstDonationDate(LocalDate firstDonationDate) { this.firstDonationDate = firstDonationDate; }
    public LocalDate getLastDonationDate() { return lastDonationDate; }
    public void setLastDonationDate(LocalDate lastDonationDate) { this.lastDonationDate = lastDonationDate; }
    public LocalDate getDataFetchedAt() { return dataFetchedAt; }
    public void setDataFetchedAt(LocalDate dataFetchedAt) { this.dataFetchedAt = dataFetchedAt; }
    public List<TopDonor> getTopDonors() { return topDonors; }
    public void setTopDonors(List<TopDonor> topDonors) { this.topDonors = topDonors; }
}