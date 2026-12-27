package com.moneyinpolitics.webofpolitics.repository;

import com.moneyinpolitics.webofpolitics.dto.EntityProfile;

import java.util.List;

/**
 * Repository: Entity profiles (companies, lobbying firms, etc.) (PostgreSQL)
 */
public interface EntityProfileRepository {
    /**
     * Get entity profile by type and ID
     */
    EntityProfile getProfile(String entityType, String id);
    
    /**
     * Get all connections for an entity
     */
    List<ConnectionRecord> getConnections(String entityType, String id);
}

class ConnectionRecord {
    private String sourceEntityId;
    private String targetEntityId;
    private String relationshipType;
    private java.time.LocalDate startDate;
    private java.time.LocalDate endDate;
    
    // Getters and setters
}
