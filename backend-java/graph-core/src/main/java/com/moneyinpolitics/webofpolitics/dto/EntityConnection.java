package com.moneyinpolitics.webofpolitics.dto;

/**
 * EntityConnection - a connected entity with the relationship type linking it
 */
public class EntityConnection {
    private String entityId;
    private String entityName;
    private String entityType;
    private String relationshipType;

    public EntityConnection() {}

    public String getEntityId() { return entityId; }
    public void setEntityId(String entityId) { this.entityId = entityId; }
    public String getEntityName() { return entityName; }
    public void setEntityName(String entityName) { this.entityName = entityName; }
    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public String getRelationshipType() { return relationshipType; }
    public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
}
