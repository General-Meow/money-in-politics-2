package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: Community submission for connection (Epic 5)
 */
public class ConnectionSubmission {
    private String submissionId;
    private String sourceEntityName;
    private String targetEntityName;
    private String relationshipType;
    private String supportingEvidence;
    private String confidenceLevel;
    
    // Getters and setters
    
    public ConnectionSubmission() {}
    
    public String getSubmissionId() { return submissionId; }
    public void setSubmissionId(String submissionId) { this.submissionId = submissionId; }
    public String getSourceEntityName() { return sourceEntityName; }
    public void setSourceEntityName(String sourceEntityName) { this.sourceEntityName = sourceEntityName; }
    public String getTargetEntityName() { return targetEntityName; }
    public void setTargetEntityName(String targetEntityName) { this.targetEntityName = targetEntityName; }
    public String getRelationshipType() { return relationshipType; }
    public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
    public String getSupportingEvidence() { return supportingEvidence; }
    public void setSupportingEvidence(String supportingEvidence) { this.supportingEvidence = supportingEvidence; }
    public String getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(String confidenceLevel) { this.confidenceLevel = confidenceLevel; }
}
