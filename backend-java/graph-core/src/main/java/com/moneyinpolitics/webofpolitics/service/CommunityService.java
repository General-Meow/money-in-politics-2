package com.moneyinpolitics.webofpolitics.service;

import java.util.List;

/**
 * Community Service - Business logic for community submissions and moderation (Epic 5)
 */
public interface CommunityService {

    /**
     * Submit a new connection for validation
     * @param submission Connection submission DTO
     * @return Submission with assigned ID
     */
    SubmissionDTO submitConnection(ConnectionSubmission submission);

    /**
     * Get moderation queue items
     * @param status Filter by status (pending, flagged, approved, rejected)
     * @return List of submissions needing review
     */
    List<SubmissionDTO> getModerationQueue(String status);

    /**
     * Review and validate a submission against trusted sources
     * @param submissionId Submission ID
     * @param decision Validation decision (approve/reject)
     * @reviewResult Result of automated/manual verification
     */
    ReviewResult reviewSubmission(String submissionId, ReviewDecision decision);

    /**
     * Get validation transparency feed
     * @param limit Number of items to return
     * @return List of recent validations/corrections
     */
    List<ValidationEvent> getValidationFeed(int limit);
}
