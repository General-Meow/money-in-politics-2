package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.ConnectionGraphData;
import com.moneyinpolitics.webofpolitics.dto.DonationsPage;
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
     * Get one page of a politician's full donation list (FR-2 pagination).
     * Page size is clamped to the 10-20 item contract.
     * @param id Politician unique identifier
     * @param page 1-based page number
     * @param size requested items per page
     * @return DonationsPage with items, total and page metadata
     */
    DonationsPage getDonationsPage(String id, int page, int size);

    /**
     * Get connected entities list for a politician
     * @param id Politician ID
     * @return List of connected entity summaries
     */
    List<EntitySummary> getConnections(String id);

    /**
     * Get quick connection graph data: all immediate connections
     * (top donors, family ties, party affiliation), ordered by priority
     * (donors first, then family ties, then the party). The mobile
     * view slices the first five; desktop renders the full set.
     * @param id Politician ID
     * @return Graph node data for visualization widget
     */
    ConnectionGraphData getQuickConnectionGraph(String id);
}
