package com.moneyinpolitics.webofpolitics.model;

import java.util.List;

/**
 * Model: Graph data for D3.js visualization (Epic 2)
 */
public class GraphData {
    private String centerNodeId;
    private List<NodeData> nodes;
    private List<EdgeData> edges;
    private int totalNodes;
    
    public void setCenterNodeId(String id) { this.centerNodeId = id; }
    public void addNode(NodeData node) { 
        if (nodes == null) nodes = new java.util.ArrayList<>();
        nodes.add(node); 
    }
    public void addEdge(EdgeData edge) { 
        if (edges == null) edges = new java.util.ArrayList<>();
        edges.add(edge); 
    }
}

class NodeData {
    private String id;
    private String label;
    private EntityType type;
    private Object properties;
    
    public void setId(String id) { this.id = id; }
    public void setLabel(String label) { this.label = label; }
    public void setType(EntityType type) { this.type = type; }
    public void setProperties(Object properties) { this.properties = properties; }
}

class EdgeData {
    private String source;
    private String target;
    private RelationshipType relationshipType;
    
    public void setSource(String source) { this.source = source; }
    public void setTarget(String target) { this.target = target; }
    public void setRelationshipType(RelationshipType type) { 
        if (relationshipType == null) relationshipType = new RelationshipType("", "");
        relationshipType.setShortCode(type.getShortCode());
    }
}
