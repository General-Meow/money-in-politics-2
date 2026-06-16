package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: Influence score breakdown for politician (Epic 3)
 */
public class PoliticianInfluenceScore {
    private String id;
    private String name;
    private Integer donorConcentrationScore;
    private Integer connectionDiversityScore;
    private Integer combinedInfluenceScore;
    
    // Getters and setters
    
    public static final int DONOR_CONCENTRATION_HIGH = 80;
    public static final int CONNECTION_DIVERSITY_HIGH = 80;
}
