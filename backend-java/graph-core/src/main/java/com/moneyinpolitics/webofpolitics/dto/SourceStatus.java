package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDateTime;

/**
 * SourceStatus - availability and health of a data ingestion source (Epic 6)
 */
public class SourceStatus {
    private String name;
    private boolean isAvailable;
    private int consecutiveFailures;
    private LocalDateTime lastSuccess;

    public SourceStatus() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public int getConsecutiveFailures() { return consecutiveFailures; }
    public void setConsecutiveFailures(int consecutiveFailures) { this.consecutiveFailures = consecutiveFailures; }
    public LocalDateTime getLastSuccess() { return lastSuccess; }
    public void setLastSuccess(LocalDateTime lastSuccess) { this.lastSuccess = lastSuccess; }
}
