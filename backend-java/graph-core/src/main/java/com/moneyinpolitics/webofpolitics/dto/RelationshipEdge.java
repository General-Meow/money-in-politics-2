package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDate;

/**
 * RelationshipEdge - a directed relationship between two entities (Epic 4)
 */
public class RelationshipEdge {
    private String sourceId;
    private String targetId;
    private String relationshipType;
    private LocalDate startDate;
    private LocalDate endDate;

    public RelationshipEdge() {}

    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getRelationshipType() { return relationshipType; }
    public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
}
