package com.moneyinpolitics.webofpolitics.service;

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
}
