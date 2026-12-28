package com.moneyinpolitics.webofpolitics.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO: graph data for the quick connection widget (Epic 1, FR-3).
 */
public class ConnectionGraphData {
    private String centerNodeId;
    private String centerEntityName;
    private List<NodeData> immediateConnections;

    public ConnectionGraphData() {}

    public String getCenterNodeId() { return centerNodeId; }
    public void setCenterNodeId(String centerNodeId) { this.centerNodeId = centerNodeId; }
    public String getCenterEntityName() { return centerEntityName; }
    public void setCenterEntityName(String name) { this.centerEntityName = name; }
    public List<NodeData> getImmediateConnections() { return immediateConnections; }
    public void setImmediateConnections(List<NodeData> immediateConnections) { this.immediateConnections = immediateConnections; }
    public void addImmediateConnection(NodeData node) {
        if (immediateConnections == null) immediateConnections = new ArrayList<>();
        immediateConnections.add(node);
    }
}