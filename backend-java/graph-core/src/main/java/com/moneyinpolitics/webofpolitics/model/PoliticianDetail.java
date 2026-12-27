package com.moneyinpolitics.webofpolitics.model;

import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;

import java.util.List;
import java.math.BigDecimal;

/**
 * Model: Full politician detail with donation overview and quick connections (Epic 1)
 */
public class PoliticianDetail {
    private String id;
    private PoliticianSummary summary;
    private List<TopDonor> topDonors;
    private BigDecimal totalDonationsReceived;
    private int uniqueDonorCount;
    
    public void setId(String id) { this.id = id; }
    public void setSummary(PoliticianSummary summary) { this.summary = summary; }
    public void addTopDonor(TopDonor donor) { 
        if (topDonors == null) topDonors = new java.util.ArrayList<>();
        topDonors.add(donor); 
    }
    
    // Additional getters and setters
}

class TopDonor {
    private String id;
    private String name;
    private BigDecimal amount;
    private EntityType entityType;
    private java.time.LocalDate donationDate;
    
    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setEntityType(EntityType type) { this.entityType = type; }
    public void setDonationDate(java.time.LocalDate date) { this.donationDate = date; }
}
