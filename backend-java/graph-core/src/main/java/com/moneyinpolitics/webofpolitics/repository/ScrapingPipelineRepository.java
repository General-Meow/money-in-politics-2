package com.moneyinpolitics.webofpolitics.repository;

import com.moneyinpolitics.webofpolitics.dto.SourceStatus;

import java.util.Map;

/**
 * Repository: Scraping pipeline status and health metrics (Epic 6)
 */
public interface ScrapingPipelineRepository {
    /**
     * Get current status of all data sources
     */
    Map<String, SourceStatus> getCurrentSourceStatuses();
    
    /**
     * Record scrape success/failure with metadata
     */
    void recordScrapeResult(String sourceName, boolean wasSuccessful, 
                           int recordsProcessed, String errorMessage);
}

