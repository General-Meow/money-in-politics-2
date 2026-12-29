package com.moneyinpolitics.webofpolitics.controller;

import com.moneyinpolitics.webofpolitics.service.EntityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Entity Details Controller - Handles detail pages for companies, lobbying firms, etc. (FR11,
 * FR12)
 *
 * <p>CORS is handled globally by the WebMvcConfigurer in WebofPoliticsApplication; a
 * per-controller {@code @CrossOrigin(origins = "*")} would conflict with it.
 */
@RestController
@RequestMapping("/api/entities")
public class EntityDetailsController {

  private final EntityService entityService;

  public EntityDetailsController(EntityService entityService) {
    this.entityService = entityService;
  }

  /**
   * Get the profile surface for one connected entity (FR-11): name, type badge, key details,
   * connections summary, source attribution, and external links. Unknown entities return 404.
   *
   * @param entityType Entity type segment (informational; ids are unique)
   * @param id Entity unique identifier
   * @return Entity profile DTO
   */
  @GetMapping("/profile/{entityType}/{id}")
  public ResponseEntity<?> getEntityProfile(
      @PathVariable String entityType, @PathVariable String id) {
    return ResponseEntity.ok(entityService.getEntityProfile(entityType, id));
  }

  @GetMapping("/relationships/{entityType}/{id}/timeline")
  public ResponseEntity<?> getRelationshipTimeline(
      @PathVariable String entityType, @PathVariable String id) {
    // Story 4.3 - Show Relationship Timeline Visualizing How Connections Evolved Over Time
    return ResponseEntity.ok("{\"status\": \"timeline loaded\"}");
  }

  @GetMapping("/connections/{entityType}/{id}")
  public ResponseEntity<?> getEntityConnections(
      @PathVariable String entityType, @PathVariable String id) {
    // Story 4.2 - Explore Detailed Profiles of Any Connected Entity
    return ResponseEntity.ok("{\"status\": \"connections retrieved\"}");
  }

  /**
   * Maps service failures (unknown entity 404, blank id 400) onto real HTTP
   * statuses. Without this, the ERROR dispatch to {@code /error} is rejected
   * by the security filter chain and every failure surfaces as a 403 with an
   * empty body (a pre-existing platform issue; fixing it globally belongs to
   * the Platform Quality epic).
   */
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<Void> handleServiceFailure(ResponseStatusException ex) {
    return ResponseEntity.status(ex.getStatusCode()).build();
  }
}