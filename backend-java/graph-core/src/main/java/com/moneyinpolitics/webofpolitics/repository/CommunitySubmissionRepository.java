package com.moneyinpolitics.webofpolitics.repository;

import java.util.List;

/**
 * Repository: Community submissions for moderation (PostgreSQL)
 */
public interface CommunitySubmissionRepository {
    /**
     * Get pending submissions in moderation queue
     */
    List<SubmissionRecord> getPendingSubmissions(String statusFilter);
    
    /**
     * Mark submission as reviewed with decision
     */
    void markAsReviewed(String submissionId, boolean isValidated, String reason);
}

class SubmissionRecord {
    private String submissionId;
    private String sourceEntityName;
    private String targetEntityName;
    private String relationshipType;
    private String confidenceLevel;
    private java.time.LocalDateTime submittedAt;
    
    // Getters and setters
}
