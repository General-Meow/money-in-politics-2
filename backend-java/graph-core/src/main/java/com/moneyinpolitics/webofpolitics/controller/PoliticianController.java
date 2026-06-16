package com.moneyinpolitics.webofpolitics.controller;

import com.moneyinpolitics.webofpolitics.model.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.service PoliticianService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * Politician Controller - Handles politician search and detail pages (FR1, FR2)
 */
@RestController
@RequestMapping("/api/politicians")
@CrossOrigin(origins = "*")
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
        // Implementation to follow Story 1.1
        return ResponseEntity.ok(politicianService.searchByQuery(query));
    }

    /**
     * Get a specific politician by ID
     * @param id Politician unique identifier
     * @return Politician detail with donation overview (FR2)
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getPoliticianDetails(@PathVariable String id) {
        // Implementation to follow Story 1.1, 1.2, 1.3
        return ResponseEntity.ok(politicianService.getDetails(id));
    }
}
