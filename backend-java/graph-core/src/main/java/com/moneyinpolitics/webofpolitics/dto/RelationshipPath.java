package com.moneyinpolitics.webofpolitics.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO: result of an entity-to-entity path search (Story 2.3, FR-18).
 *
 * <p>Paths are ordered shortest first. Physical Neo4j paths that traverse a
 * {@code Donation} node are collapsed in the service layer, so a donation
 * counts as one hop (donor → recipient) rather than two.
 */
public class RelationshipPath {
    private String sourceId;
    private String sourceName;
    private String targetId;
    private String targetName;
    private int hopLimit;
    /** Distinct entities reachable from the source within the hop limit. */
    private long totalEntitiesSearched;
    /** Suggestions shown when no path exists within the hop limit. */
    private List<String> suggestions = new ArrayList<>();
    private List<Path> paths = new ArrayList<>();

    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public int getHopLimit() { return hopLimit; }
    public void setHopLimit(int hopLimit) { this.hopLimit = hopLimit; }
    public long getTotalEntitiesSearched() { return totalEntitiesSearched; }
    public void setTotalEntitiesSearched(long totalEntitiesSearched) { this.totalEntitiesSearched = totalEntitiesSearched; }
    public List<String> getSuggestions() { return suggestions; }
    public void setSuggestions(List<String> suggestions) { this.suggestions = suggestions; }
    public List<Path> getPaths() { return paths; }
    public void setPaths(List<Path> paths) { this.paths = paths; }

    /** One path: ordered entities and the relationships between them. */
    public static class Path {
        private List<PathNode> nodes = new ArrayList<>();
        private List<PathEdge> edges = new ArrayList<>();
        /** Effective hops after donation collapsing; &gt;6 is flagged indirect. */
        private int hops;

        public List<PathNode> getNodes() { return nodes; }
        public void setNodes(List<PathNode> nodes) { this.nodes = nodes; }
        public List<PathEdge> getEdges() { return edges; }
        public void setEdges(List<PathEdge> edges) { this.edges = edges; }
        public int getHops() { return hops; }
        public void setHops(int hops) { this.hops = hops; }
    }

    public static class PathNode {
        private String id;
        private String name;
        private String entityType;

        public PathNode() {}

        public PathNode(String id, String name, String entityType) {
            this.id = id;
            this.name = name;
            this.entityType = entityType;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
    }

    public static class PathEdge {
        private String relationshipType;
        private LocalDate startDate;

        public PathEdge() {}

        public PathEdge(String relationshipType, LocalDate startDate) {
            this.relationshipType = relationshipType;
            this.startDate = startDate;
        }

        public String getRelationshipType() { return relationshipType; }
        public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    }
}
