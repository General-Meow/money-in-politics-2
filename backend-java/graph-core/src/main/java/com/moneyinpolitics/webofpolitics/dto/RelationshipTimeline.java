package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;
import java.time.LocalDate;

/**
 * DTO: Relationship timeline entries for entity (Epic 4)
 */
public class RelationshipTimeline {
    private String entityType;
    private String entityId;
    private List<RelationshipEntry> relationships;
    
    public static final int MAX_ENTRIES = 50;
    
    // Getters and setters
    
    public RelationshipTimeline() {}
    
    public void addRelationship(RelationshipEntry entry) {
        if (relationships == null) relationships = new java.util.ArrayList<>();
        relationships.add(entry);
    }
}

class RelationshipEntry {
    private String relatedEntityId;
    private String relatedEntityName;
    private String relationshipType;
    private String startDate;
    private String endDate;
    private boolean active;
    
    // Getters and setters
}
