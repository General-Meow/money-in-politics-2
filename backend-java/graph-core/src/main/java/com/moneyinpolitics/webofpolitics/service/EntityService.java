package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.EntityConnection;
import com.moneyinpolitics.webofpolitics.dto.EntityProfile;
import com.moneyinpolitics.webofpolitics.dto.RelationshipTimeline;

import java.util.List;

/**
 * Entity Service - Business logic for entity detail pages and relationship timelines (Epic 4)
 */
public interface EntityService {

    /**
     * Get entity profile with deep dive information
     * @param entityType Entity type (company, lobbying firm, individual)
     * @param id Entity unique identifier
     * @return EntityProfile DTO with comprehensive data
     */
    EntityProfile getEntityProfile(String entityType, String id);

    /**
     * Get relationship timeline for an entity
     * @param entityType Entity type
     * @param id Entity ID
     * @return Timeline data showing relationship history
     */
    RelationshipTimeline getRelationshipTimeline(String entityType, String id);

    /**
     * Get all connections for an entity
     * @param entityType Entity type
     * @param id Entity ID
     * @return List of connected entities with relationship types
     */
    List<EntityConnection> getEntityConnections(String entityType, String id);
}
