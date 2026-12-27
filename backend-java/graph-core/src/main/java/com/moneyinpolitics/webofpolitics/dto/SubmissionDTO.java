package com.moneyinpolitics.webofpolitics.dto;

/**
 * SubmissionDTO - community submission with assigned tracking ID and status
 */
public class SubmissionDTO {
    private String submissionId;
    private String status;
    private String sourceEntityName;
    private String targetEntityName;

    public SubmissionDTO() {}

    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSourceEntityName() { return sourceEntityName; }
    public void setSourceEntityName(String sourceEntityName) { this.sourceEntityName = sourceEntityName; }
    public String getTargetEntityName() { return targetEntityName; }
    public void setTargetEntityName(String targetEntityName) { this.targetEntityName = targetEntityName; }
}
