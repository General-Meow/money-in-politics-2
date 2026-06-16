package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: Politician Summary for search results and graph nodes (Epic 1)
 */
public class PoliticianSummary {
    private String id;
    private String name;
    private String role;
    private String constituency;
    private String party;
    private String jurisdiction;
    
    // Getters and setters
    
    public PoliticianSummary() {}

    public PoliticianSummary(String id, String name, String role, 
                            String constituency, String party, String jurisdiction) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.constituency = constituency;
        this.party = party;
        this.jurisdiction = jurisdiction;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getConstituency() { return constituency; }
    public void setConstituency(String constituency) { this.constituency = constituency; }
    
    public String getParty() { return party; }
    public void setParty(String party) { this.party = party; }
    
    public String getJurisdiction() { return jurisdiction; }
    public void setJurisdiction(String jurisdiction) { this.jurisdiction = jurisdiction; }
}
