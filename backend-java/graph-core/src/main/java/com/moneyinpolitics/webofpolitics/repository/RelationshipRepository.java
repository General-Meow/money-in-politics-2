package com.moneyinpolitics.webofpolitics.repository;

import com.moneyinpolitics.webofpolitics.dto.RelationshipEdge;

import java.util.List;

/**
 * Repository: Relationship edges for graph queries (Neo4j)
 */
public interface RelationshipRepository {
    /**
     * Find all relationships connected to an entity
     */
    List<RelationshipEdge> findBySourceId(String sourceId);
    
    /**
     * Find relationships between two entities within hop limit
     */
    List<PathResult> findPathsWithHopLimit(String sourceId, String targetId, int hopLimit);
}

class PathResult {
    private List<NodeAndEdge> nodesAndEdges;
    private List<String> relationshipTypes;
    
    // Getters and setters
}

class NodeAndEdge {
    private String nodeId;
    private String entityType;
    private String entityName;
    private String relationshipType;
    
    // Getters and setters
}
