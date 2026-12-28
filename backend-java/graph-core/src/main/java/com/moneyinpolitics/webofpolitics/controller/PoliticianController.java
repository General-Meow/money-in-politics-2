package com.moneyinpolitics.webofpolitics.controller;

import com.moneyinpolitics.webofpolitics.service.PoliticianService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Politician Controller - Handles politician search and detail pages (FR1, FR2)
 *
 * <p>CORS is handled globally by the WebMvcConfigurer in WebofPoliticsApplication;
 * a per-controller {@code @CrossOrigin(origins = "*")} would conflict with it.
 */
@RestController
@RequestMapping("/api/politicians")
public class PoliticianController {

    @Autowired
    private PoliticianService politicianService;

    /**
     * Search for politicians by name or constituency
     * @param query Search query (name or partial constituency)
     * @return List of matching politician summaries
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchPoliticians(@RequestParam String query) {
        return ResponseEntity.ok(politicianService.searchByQuery(query));
    }

    /**
     * Get a specific politician by ID
     * @param id Politician unique identifier
     * @return Politician detail with donation overview (FR2)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPoliticianDetails(@PathVariable String id) {
        return ResponseEntity.ok(politicianService.getDetails(id));
    }

    /**
     * Get one page of a politician's full donation list (FR-2 pagination).
     * Page size is clamped to the 10-20 item contract; unknown politicians 404.
     *
     * @param id     Politician unique identifier
     * @param page   1-based page number (default 1)
     * @param size   items per page, clamped to 10-20 (default 15)
     */
    @GetMapping("/{id}/donations")
    public ResponseEntity<?> getPoliticianDonations(@PathVariable String id,
                                                    @RequestParam(defaultValue = "1") int page,
                                                    @RequestParam(defaultValue = "15") int size) {
        return ResponseEntity.ok(politicianService.getDonationsPage(id, page, size));
    }

    /**
     * Get the quick connection graph for a politician (FR-3): the central
     * node plus all immediate connections (top donors, family ties, party
     * affiliation). Unknown politicians return 404.
     *
     * @param id Politician unique identifier
     */
    @GetMapping("/{id}/connections")
    public ResponseEntity<?> getQuickConnectionGraph(@PathVariable String id) {
        return ResponseEntity.ok(politicianService.getQuickConnectionGraph(id));
    }
}