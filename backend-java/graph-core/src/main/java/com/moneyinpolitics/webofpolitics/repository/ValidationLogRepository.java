package com.moneyinpolitics.webofpolitics.repository;

import com.moneyinpolitics.webofpolitics.dto.ValidationEvent;
import com.moneyinpolitics.webofpolitics.dto.ValidationEventType;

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

