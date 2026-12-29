package com.moneyinpolitics.webofpolitics.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO: entity profile for the entity detail page (Epic 4, FR-11).
 *
 * <p>Carries the profile surface (name, type badge, key details), a summary
 * of connections to politicians and other entities, source attribution for
 * the displayed information, and any external links the entity has.
 */
public class EntityProfile {
  private String entityId;
  private String name;
  private String entityType;
  private String donorStatus;
  private String source;
  private String sourceFetchedAt;
  private List<ExternalLink> externalLinks = new ArrayList<>();
  private List<EntityConnection> connections = new ArrayList<>();

  public EntityProfile() {}

  public String getEntityId() {
    return entityId;
  }

  public void setEntityId(String entityId) {
    this.entityId = entityId;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getEntityType() {
    return entityType;
  }

  public void setEntityType(String entityType) {
    this.entityType = entityType;
  }

  public String getDonorStatus() {
    return donorStatus;
  }

  public void setDonorStatus(String donorStatus) {
    this.donorStatus = donorStatus;
  }

  public String getSource() {
    return source;
  }

  public void setSource(String source) {
    this.source = source;
  }

  public String getSourceFetchedAt() {
    return sourceFetchedAt;
  }

  public void setSourceFetchedAt(String sourceFetchedAt) {
    this.sourceFetchedAt = sourceFetchedAt;
  }

  public List<ExternalLink> getExternalLinks() {
    return externalLinks;
  }

  public void setExternalLinks(List<ExternalLink> externalLinks) {
    this.externalLinks = externalLinks;
  }

  public List<EntityConnection> getConnections() {
    return connections;
  }

  public void setConnections(List<EntityConnection> connections) {
    this.connections = connections;
  }
}