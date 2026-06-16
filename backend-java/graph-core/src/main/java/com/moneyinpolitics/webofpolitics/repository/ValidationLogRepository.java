package com.moneyinpolitics.webofpolitics.repository;

import java.util.List;

/**
 * Repository: Validation transparency layer (Epic 6)
 */
public interface ValidationLogRepository {
    /**
     * Get recent validation/correction events
     */
    List<ValidationEvent> getRecentEvents(int limit);
    
    /**
     * Record validation or correction event
     */
    void recordEvent(ValidationEventType type, String entityIds, String description);
}

class ValidationEvent {
    private java.time.LocalDateTime timestamp;
    private ValidationEventType eventType;
    private String affectedEntities;
    private String description;
    
    // Getters and setters
    
    public enum ValidationEventType {
        VALIDATION_APPROVED, VALIDATION_REJECTED, DATA_CORRECTION, COMMUNITY_CONTRIBUTION
    }
}
