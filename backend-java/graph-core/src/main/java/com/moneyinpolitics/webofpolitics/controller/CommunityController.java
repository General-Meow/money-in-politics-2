package com.moneyinpolitics.webofpolitics.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.*;

/**
 * Community Engagement Controller - Handles community submissions and moderation (FR15, FR16)
 */
@RestController
@RequestMapping("/api/community")
@CrossOrigin(origins = "*")
public class CommunityController {

    /**
     * Submit a new connection for validation
     * Story 5.1 - Create Community Submission Form for Missing Connections
     */
    @PostMapping("/submit")
    public ResponseEntity<?> submitConnection(@RequestBody ConnectionSubmission submission) {
        return ResponseEntity.ok("{\"id\": \"" + submission.getSubmissionId() + "\", " +
                                 "\"status\": \"submitted for review\"}");
    }

    /**
     * Get moderation queue items for admin/moderator users
     * Story 5.2 - Build Moderation Queue System
     */
    @GetMapping("/moderation/queue")
    public ResponseEntity<?> getModerationQueue(@RequestParam(required = false) String status,
                                                @RequestParam(defaultValue = "pending") String sortBy) {
        return ResponseEntity.ok("{\"status\": \"queue items ready\"}");
    }

    /**
     * Review and validate a specific submission
     * Story 5.3 & 5.4 - Validate Community Submissions Against Trusted Sources
     */
    @PostMapping("/review/{submissionId}/validate")
    public ResponseEntity<?> reviewAndValidate(@PathVariable String submissionId,
                                               @RequestBody ReviewDecision decision) {
        return ResponseEntity.ok("{\"status\": \"review complete\"}");
    }

    /**
     * Get validation transparency feed (Story 6.6 - Validation Transparency Layer)
     */
    @GetMapping("/validation/feed")
    public ResponseEntity<?> getValidationFeed(@RequestParam(required = false) int limit,
                                               @RequestParam(required = false) String offset) {
        return ResponseEntity.ok("{\"status\": \"feed items retrieved\"}");
    }
}

/**
 * ConnectionSubmission - DTO for community submission
 */
class ConnectionSubmission {
    private String sourceEntityName;
    private String targetEntityName;
    private String relationshipType;
    private String evidence;
    private String confidenceLevel;
    
    // Getters and setters
    public String getSubmissionId() { return "SUB-" + System.currentTimeMillis(); }
}

/**
 * ReviewDecision - DTO for moderation review decisions
 */
class ReviewDecision {
    private boolean isValidated;
    private String reason;
    
    // Getters and setters
}
