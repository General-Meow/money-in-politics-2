package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * DataValidationResult - outcome of validating historical data for a period (Epic 6)
 */
public class DataValidationResult {
    private String periodStart;
    private String periodEnd;
    private int recordsValidated;
    private int recordsRejected;
    private List<String> errors;

    public DataValidationResult() {}

    public String getPeriodStart() { return periodStart; }
    public void setPeriodStart(String periodStart) { this.periodStart = periodStart; }
    public String getPeriodEnd() { return periodEnd; }
    public void setPeriodEnd(String periodEnd) { this.periodEnd = periodEnd; }
    public int getRecordsValidated() { return recordsValidated; }
    public void setRecordsValidated(int recordsValidated) { this.recordsValidated = recordsValidated; }
    public int getRecordsRejected() { return recordsRejected; }
    public void setRecordsRejected(int recordsRejected) { this.recordsRejected = recordsRejected; }
    public List<String> getErrors() { return errors; }
    public void setErrors(List<String> errors) { this.errors = errors; }
}
