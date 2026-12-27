package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * SecurityScanReport - results of a platform security scan (Epic 6)
 */
public class SecurityScanReport {
    private String scanTimestamp;
    private int vulnerabilityCount;
    private List<String> findings;

    public SecurityScanReport() {}

    public String getScanTimestamp() { return scanTimestamp; }
    public void setScanTimestamp(String scanTimestamp) { this.scanTimestamp = scanTimestamp; }
    public int getVulnerabilityCount() { return vulnerabilityCount; }
    public void setVulnerabilityCount(int vulnerabilityCount) { this.vulnerabilityCount = vulnerabilityCount; }
    public List<String> getFindings() { return findings; }
    public void setFindings(List<String> findings) { this.findings = findings; }
}
