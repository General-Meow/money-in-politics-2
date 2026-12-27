package com.moneyinpolitics.webofpolitics.dto;

import com.moneyinpolitics.webofpolitics.model.GraphData;

/**
 * TimelineData - graph data filtered to a historical date range (Story 2.2)
 */
public class TimelineData {
    private String startDate;
    private String endDate;
    private GraphData graph;

    public TimelineData() {}

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }
    public String getEndDate() { return endDate; }
    public void setEndDate(String endDate) { this.endDate = endDate; }
    public GraphData getGraph() { return graph; }
    public void setGraph(GraphData graph) { this.graph = graph; }
}
