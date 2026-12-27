package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.ProcessedData;
import com.moneyinpolitics.webofpolitics.dto.ScrapeResult;
import com.moneyinpolitics.webofpolitics.dto.SourceStatus;

import java.util.List;
import java.util.Map;

/**
 * Scraping Service - Handles automated data ingestion from UK government sources (Epic 6)
 */
public interface ScrapingService {

    /**
     * Ingest new data from a specified source
     * @param source Source name (e.g., "electoral_commission", "parliament_uk")
     * @return ScrapeResult with success status and records processed
     */
    ScrapeResult ingestFromSource(String source);

    /**
     * Get status of all data sources
     * @return Map of source name to availability status
     */
    Map<String, SourceStatus> getSourceStatuses();

    /**
     * Process scraped data with fallback mechanisms
     * @param rawData Raw data from scraping operation
     * @return ProcessedData with validated entities and relationships
     */
    ProcessedData processDataWithFallbacks(String rawData);
}
