package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.ConnectionGraphData;
import com.moneyinpolitics.webofpolitics.dto.EntitySummary;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.model.PoliticianDetail;

import java.util.List;

/**
 * Politician Service - Business logic for politician-related operations (Epic 1)
 */
public interface PoliticianService {

    /**
     * Search politicians by name or constituency
     * @param query Search query string
     * @return List of politician summaries
     */
    List<PoliticianSummary> searchByQuery(String query);

    /**
     * Get full politician details including donation overview
     * @param id Politician unique identifier
     * @return PoliticianDetail DTO with summary and top donors
     */
    PoliticianDetail getDetails(String id);

    /**
     * Get connected entities list for a politician
     * @param id Politician ID
     * @return List of connected entity summaries
     */
    List<EntitySummary> getConnections(String id);

    /**
     * Get quick connection graph data (top 5 connections)
     * @param id Politician ID
     * @return Graph node data for visualization widget
     */
    ConnectionGraphData getQuickConnectionGraph(String id);
}
