package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDateTime;

/**
 * ValidationEvent - entry in the validation transparency feed (Story 6.6)
 */
public class ValidationEvent {
    private LocalDateTime timestamp;
    private ValidationEventType eventType;
    private String affectedEntities;
    private String description;

    public ValidationEvent() {}

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
    public ValidationEventType getEventType() { return eventType; }
    public void setEventType(ValidationEventType eventType) { this.eventType = eventType; }
    public String getAffectedEntities() { return affectedEntities; }
    public void setAffectedEntities(String affectedEntities) { this.affectedEntities = affectedEntities; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
