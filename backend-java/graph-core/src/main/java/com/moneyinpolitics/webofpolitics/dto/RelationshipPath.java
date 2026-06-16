package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * DTO: Path result for entity-to-entity pathfinding (Epic 2)
 */
public class RelationshipPath {
    private List<PathSegment> segments;
    private String shortest;
    
    public void setSegments(List<PathSegment> segments) { this.segments = segments; }
    public void setShortest(String shortest) { this.shortest = shortest; }
}

class PathSegment {
    private String entityId;
    private String entityName;
    private String entityType;
    private String relationshipTypeToNext;
    
    public void setEntityId(String id) { this.entityId = id; }
    public void setEntityName(String name) { this.entityName = name; }
    public void setEntityType(String type) { this.entityType = type; }
    public void setRelationshipTypeToNext(String type) { this.relationshipTypeToNext = type; }
}
