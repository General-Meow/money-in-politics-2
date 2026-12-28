package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * DTO: one page of a politician's full donation list (FR-2 pagination, 10–20 items per page).
 */
public class DonationsPage {
    private List<DonationRecord> donations;
    private long total;
    private int page;
    private int size;
    private int totalPages;

    public DonationsPage() {}

    public DonationsPage(List<DonationRecord> donations, long total, int page, int size) {
        this.donations = donations;
        this.total = total;
        this.page = page;
        this.size = size;
        this.totalPages = size == 0 ? 0 : (int) ((total + size - 1) / size);
    }

    public List<DonationRecord> getDonations() { return donations; }
    public void setDonations(List<DonationRecord> donations) { this.donations = donations; }
    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }
    public int getTotalPages() { return totalPages; }
    public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
}