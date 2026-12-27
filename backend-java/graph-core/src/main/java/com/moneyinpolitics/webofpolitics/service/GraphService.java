package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.ExportPackage;
import com.moneyinpolitics.webofpolitics.dto.GraphExport;
import com.moneyinpolitics.webofpolitics.dto.RelationshipPath;
import com.moneyinpolitics.webofpolitics.dto.TimelineData;
import com.moneyinpolitics.webofpolitics.model.GraphData;

import java.util.List;

/**
 * Graph Service - Business logic for network visualization and exploration (Epic 2)
 */
public interface GraphService {

    /**
     * Load graph for exploration with pan/zoom support
     * @param centerNode Central entity to start from
     * @param entityType EntityType filter (optional)
     * @return Graph data ready for D3.js visualization
     */
    GraphData exploreGraph(String centerNode, String entityType);

    /**
     * Get timeline data for historical exploration
     * @param startDate Start date for historical view
     * @param endDate End date for historical view
     * @return Timeline graph data filtered by date range
     */
    TimelineData getTimelineData(String startDate, String endDate);

    /**
     * Export graph snapshot in specified format
     * @param format Output format (JSON, GDV)
     * @param entityType EntityType filter
     * @return Export metadata and file content
     */
    GraphExport exportSnapshot(String format, String entityType);

    /**
     * Export relationship list for article/research use
     * @param format Output format (CSV)
     * @param entityIds Entities to include
     * @return Export data in CSV format
     */
    String exportRelationshipList(String format, List<String> entityIds);

    /**
     * Find path between two entities within hop limit
     * @param source Source entity name or ID
     * @param target Target entity name or ID
     * @param hopLimit Maximum hops to traverse
     * @return List of paths found
     */
    List<RelationshipPath> findPathBetween(String source, String target, int hopLimit);

    /**
     * Apply filters to graph view
     * @param entityType Entity type filter
     * @param startDate Start date for time filtering
     * @param endDate End date for time filtering
     * @return Filtered graph data
     */
    GraphData applyFilters(String entityType, String startDate, String endDate);

    /**
     * Export publication-ready package (PNG + JSON + CSV)
     * @param format Primary export format
     * @param entityType Entity type to focus on
     * @return Publication package metadata
     */
    ExportPackage createPublicationPackage(String format, String entityType);
}
