package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: Result of scraping operation with fallback handling (Epic 6)
 */
public class ScrapeResult {
    private String sourceName;
    private boolean wasSuccessful;
    private int recordsProcessed;
    private boolean usedFallbackSource;
    
    // Getters and setters
    
    public ScrapeResult() {}
}
