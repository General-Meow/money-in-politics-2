package com.moneyinpolitics.webofpolitics.dto;

/**
 * ProcessedData - raw scrape output after processing and fallback handling (Epic 6)
 */
public class ProcessedData {
    private String processedData;
    private String sourceUsed;
    private boolean fallbackUsed;

    public ProcessedData() {}

    public String getProcessedData() { return processedData; }
    public void setProcessedData(String processedData) { this.processedData = processedData; }
    public String getSourceUsed() { return sourceUsed; }
    public void setSourceUsed(String sourceUsed) { this.sourceUsed = sourceUsed; }
    public boolean isFallbackUsed() { return fallbackUsed; }
    public void setFallbackUsed(boolean fallbackUsed) { this.fallbackUsed = fallbackUsed; }
}
