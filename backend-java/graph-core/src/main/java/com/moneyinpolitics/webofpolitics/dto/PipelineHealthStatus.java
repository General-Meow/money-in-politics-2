package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDateTime;

/**
 * DTO: Pipeline health status with metrics (Epic 6)
 */
public class PipelineHealthStatus {
    private String sourceName;
    private boolean isHealthy;
    private int lastSuccessfulRun;
    private int failedAttempts;
    private LocalDateTime lastFailure;
    
    // Getters and setters
    
    public PipelineHealthStatus() {}
}
