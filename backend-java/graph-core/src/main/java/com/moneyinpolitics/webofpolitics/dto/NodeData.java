package com.moneyinpolitics.webofpolitics.dto;

/**
 * DTO: one node in a connection graph visualisation (Epic 1, FR-3).
 */
public class NodeData {
    private String entityId;
    private String name;
    private String entityType;
    private String relationshipType;
    private Integer priority;

    public NodeData() {}

    public String getEntityId() { return entityId; }
    public void setEntityId(String id) { this.entityId = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String type) { this.entityType = type; }
    public String getRelationshipType() { return relationshipType; }
    public void setRelationshipType(String type) { this.relationshipType = type; }
    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }
}