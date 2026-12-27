package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.DataValidationResult;
import com.moneyinpolitics.webofpolitics.dto.PipelineHealthStatus;
import com.moneyinpolitics.webofpolitics.dto.SecurityScanReport;

/**
 * Platform Quality Service - Business logic for NFR implementation (Epic 6)
 */
public interface PlatformQualityService {

    /**
     * Check and report data pipeline health
     * @return PipelineHealthStatus with metrics
     */
    PipelineHealthStatus checkPipelineHealth();

    /**
     * Run OWASP security scan
     * @return SecurityScanReport with vulnerability findings
     */
    SecurityScanReport runSecurityScan();

    /**
     * Validate data integrity for historical exports
     * @param startDate Start date for validation range
     * @param endDate End date for validation range
     * @return ValidationReport with quality metrics
     */
    DataValidationResult validateHistoricalData(String startDate, String endDate);
}
