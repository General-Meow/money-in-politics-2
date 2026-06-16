package com.moneyinpolitics.webofpolitics.config;

import org.springframework.stereotype.Service;

/**
 * Scraping Configuration - Source preferences and fallback mechanisms (NFR6, NFR7)
 */
@Service
public class ScrapingConfig {

    // Primary data sources (ordered by preference)
    public static final String[] PRIMARY_SOURCES = {
        "electoral_commission",
        "parliament_uk",
        "companies_house"
    };

    // Fallback sources when primary unavailable
    public static final String[] FALLBACK_SOURCES = {
        "api_v1_legacy",  // Legacy API versions
        "web_scrape_cached",  // Cached web data
        "archived_datasets"   // Wayback Machine archives
    };

    // Scraping configuration limits
    public static final int MAX_REQUESTS_PER_MINUTE = 60;
    public static final long CACHE_TTL_HOURS = 24;  // For political donation data
    
    // Compliance settings
    public static final boolean RESPECT_ROBOTS_TXT = true;
    public static final boolean USE_OFFICIAL_APIS_FIRST = true;
    
    // Data provenance tracking header
    public static final String DATA_SOURCE_HEADER = "X-Data-Source";
}
