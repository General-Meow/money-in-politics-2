package com.moneyinpolitics.webofpolitics.dto;

/**
 * ReviewResult - outcome of validating a community submission against trusted sources
 */
public class ReviewResult {
    private String submissionId;
    private boolean validated;
    private String reason;

    public ReviewResult() {}

    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public boolean isValidated() { return validated; }
    public void setValidated(boolean validated) { this.validated = validated; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
