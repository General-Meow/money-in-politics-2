package com.moneyinpolitics.webofpolitics.service;

import java.util.List;

import com.moneyinpolitics.webofpolitics.dto.RelationshipPath;
import com.moneyinpolitics.webofpolitics.model.GraphData;

/**
 * Graph Service — advanced exploration (Story 2.1).
 *
 * <p>Export, pathfinding and filter methods from the original epic scaffold
 * are re-added by Stories 2.2 and 2.3 when those capabilities are built.
 */
public interface GraphService {

    /**
     * Load the exploration graph for a centre entity: the centre node plus
     * its immediate neighbours (donation edges carry their donation date so
     * the exploration timeline can filter them; undated edges such as party
     * affiliation carry a null start date).
     *
     * @param centerNodeId stable id of the centre entity (e.g. {@code mp-4356})
     * @return graph data ready for the exploration view
     * @throws org.springframework.web.server.ResponseStatusException 404 when no entity has that id
     */
    GraphData exploreGraph(String centerNodeId);

    /**
     * Search entities (politicians, parties, donors) by name fragment for the
     * pathfinding dialog's search-as-you-type inputs (Story 2.3).
     */
    List<GraphData.NodeData> searchEntities(String query);

    /**
     * Find paths between two entities within a hop limit (Story 2.3, FR-18).
     * Paths that traverse a Donation node are collapsed so a donation counts
     * as one hop; results are ordered shortest first.
     *
     * @throws org.springframework.web.server.ResponseStatusException 400 when
     *     source equals target, an id is blank, or the hop limit is out of 1-10;
     *     404 when either entity does not exist
     */
    RelationshipPath findPaths(String sourceId, String targetId, int hopLimit);
}
