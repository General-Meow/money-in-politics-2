package com.moneyinpolitics.webofpolitics.controller;

import org.springframework.http.ResponseEntity;

import com.moneyinpolitics.webofpolitics.service.GraphService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Graph Exploration Controller - Handles network visualization APIs (FR4, FR5)
 *
 * <p>CORS is handled globally by the WebMvcConfigurer in WebofPoliticsApplication;
 * a per-controller {@code @CrossOrigin(origins = "*")} would conflict with it.
 */
@RestController
@RequestMapping("/api/graph")
public class GraphController {

    private final GraphService graphService;

    public GraphController(GraphService graphService) {
        this.graphService = graphService;
    }

    @GetMapping("/explore/{centerNode}")
    public ResponseEntity<?> exploreGraph(@PathVariable String centerNode) {
        // Story 2.1 - Advanced Graph Exploration with Pan/Zoom
        return ResponseEntity.ok(graphService.exploreGraph(centerNode));
    }

    @GetMapping("/timeline")
    public ResponseEntity<?> getTimelineData(@RequestParam(required = false) String startDate,
                                             @RequestParam(required = false) String endDate) {
        // Story 2.2 - Historical Timeline Slider
        return ResponseEntity.ok("{\"status\": \"timeline data ready\"}");
    }

    @GetMapping("/export/snapshot")
    public ResponseEntity<?> exportGraphSnapshot(@RequestParam String format, 
                                                 @RequestParam(required = false) Boolean withFilters) {
        // Story 2.3 - Export Graph Snapshots as JSON/GDV Formats
        return ResponseEntity.ok("{\"status\": \"snapshot exported\"}");
    }

    @GetMapping("/export/relationships")
    public ResponseEntity<?> exportRelationships(@RequestParam String format, 
                                                  @RequestParam String entityIds) {
        // Story 2.4 - Download Relationship Lists for Articles/Research
        return ResponseEntity.ok("{\"status\": \"relationship list exported\"}");
    }

    @GetMapping("/entities/search")
    public ResponseEntity<?> searchEntities(@RequestParam(required = false) String q) {
        // Story 2.3 - search-as-you-type entity inputs for the path tool
        return ResponseEntity.ok(graphService.searchEntities(q));
    }

    @GetMapping("/pathfind")
    public ResponseEntity<?> findPathBetweenEntities(@RequestParam String source,
                                                      @RequestParam String target,
                                                      @RequestParam(defaultValue = "3") int hopLimit) {
        // Story 2.6 - Entity-to-Entity Pathfinding Tool
        return ResponseEntity.ok(graphService.findPaths(source, target, hopLimit));
    }

    @GetMapping("/filters")
    public ResponseEntity<?> applyFilters(@RequestParam(required = false) String entityType,
                                          @RequestParam(required = false) String startDate,
                                          @RequestParam(required = false) String endDate) {
        // Story 2.7 - Filter and Search by Entity Type
        return ResponseEntity.ok("{\"status\": \"filters applied\"}");
    }

    @GetMapping("/export/journalist")
    public ResponseEntity<?> exportForPublication(@RequestParam String format,
                                                  @RequestParam(required = false) String entityType) {
        // Story 2.3 - Export for Journalistic Use (merged from former Story 2.8)
        return ResponseEntity.ok("{\"status\": \"publication package prepared\"}");
    }
}
