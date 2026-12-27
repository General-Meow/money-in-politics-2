package com.moneyinpolitics.webofpolitics.controller;

import com.moneyinpolitics.webofpolitics.dto.EntityConnection;
import com.moneyinpolitics.webofpolitics.dto.EntityProfile;
import com.moneyinpolitics.webofpolitics.dto.RelationshipTimeline;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Entity Details Controller - Handles detail pages for companies, lobbying firms, etc. (FR11, FR12)
 */
@RestController
@RequestMapping("/api/entities")
@CrossOrigin(origins = "*")
public class EntityDetailsController {

    @GetMapping("/profile/{entityType}/{id}")
    public ResponseEntity<?> getEntityProfile(@PathVariable String entityType, 
                                              @PathVariable String id) {
        // Story 4.1 - Create Entity Detail Pages with Deep Dives
        return ResponseEntity.ok("{\"status\": \"profile loaded\"}");
    }

    @GetMapping("/relationships/{entityType}/{id}/timeline")
    public ResponseEntity<?> getRelationshipTimeline(@PathVariable String entityType, 
                                                      @PathVariable String id) {
        // Story 4.2 - Show Relationship Timeline Visualizing How Connections Evolved Over Time
        return ResponseEntity.ok("{\"status\": \"timeline loaded\"}");
    }

    @GetMapping("/connections/{entityType}/{id}")
    public ResponseEntity<?> getEntityConnections(@PathVariable String entityType, 
                                                   @PathVariable String id) {
        // Story 4.3 - Explore Detailed Profiles of Any Connected Entity
        return ResponseEntity.ok("{\"status\": \"connections retrieved\"}");
    }
}
