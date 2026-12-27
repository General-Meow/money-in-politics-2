package com.moneyinpolitics.webofpolitics.dto;

/**
 * EntitySummary - lightweight summary of a connected entity (used in connection lists)
 */
public class EntitySummary {
    private String id;
    private String name;
    private String entityType;
    private String relationshipType;

    public EntitySummary() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getRelationshipType() { return relationshipType; }
    public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
}
