package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * DTO: Connection graph data for visualization widget (Epic 1)
 */
public class ConnectionGraphData {
    private String centerNodeId;
    private String centerEntityName;
    private List<NodeData> immediateConnections;
    
    public ConnectionGraphData() {}
    
    public void setCenterNodeId(String centerNodeId) { this.centerNodeId = centerNodeId; }
    public void setCenterEntityName(String name) { this.centerEntityName = name; }
    public void addImmediateConnection(NodeData node) { 
        if (immediateConnections == null) immediateConnections = new java.util.ArrayList<>();
        immediateConnections.add(node); 
    }
    
    // Getters and setters for other properties
}

class NodeData {
    private String entityId;
    private String name;
    private String entityType;
    private String relationshipType;
    private Integer priority;
    
    public void setEntityId(String id) { this.entityId = id; }
    public void setName(String name) { this.name = name; }
    public void setEntityType(String type) { this.entityType = type; }
    public void setRelationshipType(String type) { this.relationshipType = type; }
    public void setPriority(Integer priority) { this.priority = priority; }
}
