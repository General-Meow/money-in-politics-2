package com.moneyinpolitics.webofpolitics.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Model: graph data for the advanced exploration view (Story 2.1).
 *
 * <p>Nodes carry a stable id, display label and entity type; edges carry
 * source/target ids, the relationship type and the date the relationship
 * started (null when undated, e.g. a current party affiliation). The
 * exploration timeline filters edges by {@link EdgeData#getStartDate()}.
 */
public class GraphData {
    private String centerNodeId;
    private String centerEntityName;
    private List<NodeData> nodes = new ArrayList<>();
    private List<EdgeData> edges = new ArrayList<>();

    public String getCenterNodeId() { return centerNodeId; }
    public void setCenterNodeId(String centerNodeId) { this.centerNodeId = centerNodeId; }

    public String getCenterEntityName() { return centerEntityName; }
    public void setCenterEntityName(String centerEntityName) { this.centerEntityName = centerEntityName; }

    public List<NodeData> getNodes() { return nodes; }
    public void setNodes(List<NodeData> nodes) { this.nodes = nodes == null ? new ArrayList<>() : nodes; }

    public List<EdgeData> getEdges() { return edges; }
    public void setEdges(List<EdgeData> edges) { this.edges = edges == null ? new ArrayList<>() : edges; }

    public void addNode(NodeData node) { nodes.add(node); }
    public void addEdge(EdgeData edge) { edges.add(edge); }

    /** A graph node: stable id, display label, entity type. */
    public static class NodeData {
        private String id;
        private String label;
        private String entityType;

        public NodeData() {}

        public NodeData(String id, String label, String entityType) {
            this.id = id;
            this.label = label;
            this.entityType = entityType;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getLabel() { return label; }
        public void setLabel(String label) { this.label = label; }
        public String getEntityType() { return entityType; }
        public void setEntityType(String entityType) { this.entityType = entityType; }
    }

    /** A directed graph edge with the date its relationship started (nullable). */
    public static class EdgeData {
        private String source;
        private String target;
        private String relationshipType;
        private LocalDate startDate;

        public EdgeData() {}

        public EdgeData(String source, String target, String relationshipType, LocalDate startDate) {
            this.source = source;
            this.target = target;
            this.relationshipType = relationshipType;
            this.startDate = startDate;
        }

        public String getSource() { return source; }
        public void setSource(String source) { this.source = source; }
        public String getTarget() { return target; }
        public void setTarget(String target) { this.target = target; }
        public String getRelationshipType() { return relationshipType; }
        public void setRelationshipType(String relationshipType) { this.relationshipType = relationshipType; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    }
}
