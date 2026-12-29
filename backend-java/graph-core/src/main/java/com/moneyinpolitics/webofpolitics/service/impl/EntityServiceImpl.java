package com.moneyinpolitics.webofpolitics.service.impl;

import com.moneyinpolitics.webofpolitics.dto.EntityConnection;
import com.moneyinpolitics.webofpolitics.dto.EntityProfile;
import com.moneyinpolitics.webofpolitics.dto.RelationshipTimeline;
import com.moneyinpolitics.webofpolitics.seed.SeedGraphRepository;
import com.moneyinpolitics.webofpolitics.service.EntityService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.neo4j.driver.types.Node;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Entity detail service (Story 4.1, FR-11).
 *
 * <p>Resolves a connected entity (a donor node or a political party node) by its globally
 * unique id and returns the profile surface for the entity detail page: name, type badge,
 * key details, a connections summary, source attribution, and external links. Unknown ids
 * return 404.
 */
@Service
public class EntityServiceImpl implements EntityService {

  private final Driver driver;

  public EntityServiceImpl(Driver driver) {
    this.driver = driver;
  }

  @Override
  public EntityProfile getEntityProfile(String entityType, String id) {
    String nodeId = requireId(id);
    try (Session session = driver.session()) {
      Record centre = findEntityNode(session, nodeId);
      if (centre == null) {
        throw notFound(nodeId);
      }
      Node node = centre.get("n").asNode();
      String label = node.labels().iterator().next();

      EntityProfile profile = new EntityProfile();
      profile.setEntityId(nodeId);
      profile.setName(textOrNull(centre.get("name")));
      profile.setEntityType(entityTypeOf(label, centre));
      profile.setDonorStatus(textOrNull(centre.get("donorStatus")));
      profile.setSource(sourceOf(label, centre));
      profile.setSourceFetchedAt(fetchedAtOf(centre));
      // External links: seeded entity data carries no external resources yet; the section
      // stays empty until a source provides them.
      profile.setExternalLinks(new ArrayList<>());
      profile.setConnections(connectionsOf(session, nodeId, label));
      return profile;
    }
  }

  @Override
  public RelationshipTimeline getRelationshipTimeline(String entityType, String id) {
    // Story 4.3 delivers the relationship timeline; this service only backs the story 4.1
    // profile surface for now.
    throw new UnsupportedOperationException("Relationship timeline is delivered by story 4.3");
  }

  @Override
  public List<EntityConnection> getEntityConnections(String entityType, String id) {
    String nodeId = requireId(id);
    try (Session session = driver.session()) {
      Record centre = findEntityNode(session, nodeId);
      if (centre == null) {
        throw notFound(nodeId);
      }
      String label = centre.get("n").asNode().labels().iterator().next();
      return connectionsOf(session, nodeId, label);
    }
  }

  private String requireId(String id) {
    if (id == null || id.trim().isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entity id is required");
    }
    return id.trim();
  }

  private ResponseStatusException notFound(String nodeId) {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found: " + nodeId);
  }

  private String textOrNull(Value value) {
    return value == null || value.isNull() ? null : value.asString();
  }

  /**
   * Source attribution. Donor nodes seeded through the donation upsert carry
   * no source of their own; every donor in the platform comes from the
   * Electoral Commission register, so that is the honest fallback (the seed
   * file itself is owned by the platform-quality cleanup).
   */
  private String sourceOf(String label, Record centre) {
    String source = textOrNull(centre.get("source"));
    if (source == null && "Donor".equals(label)) {
      return SeedGraphRepository.SOURCE_EC_REGISTER;
    }
    return source;
  }

  /**
   * Fetch timestamp for attribution: the node's own, else the earliest
   * provenance carried by its donation records.
   */
  private String fetchedAtOf(Record centre) {
    String fetchedAt = textOrNull(centre.get("fetchedAt"));
    return fetchedAt != null ? fetchedAt : textOrNull(centre.get("donationFetchedAt"));
  }

  /**
   * Finds the entity node by id. Entity ids are namespaced and unique across labels (seed
   * constraints), so the {@code entityType} path segment is informational and never used to
   * narrow the lookup.
   */
  private Record findEntityNode(Session session, String nodeId) {
    List<Record> records =
        session.run(
            """
            MATCH (n)
            WHERE n.id = $id AND (n:Donor OR n:PoliticalParty)
            OPTIONAL MATCH (n)-[:FROM_DONOR]->(don:Donation)
            RETURN n, n.name AS name, n.entityType AS entityType,
                   n.donorStatus AS donorStatus, n.source AS source,
                   CASE WHEN n.fetchedAt IS NULL THEN null
                        ELSE toString(n.fetchedAt) END AS fetchedAt,
                   toString(max(don.fetchedAt)) AS donationFetchedAt
            """,
            Map.of("id", nodeId))
            .list();
    return records.isEmpty() ? null : records.get(0);
  }

  private String entityTypeOf(String label, Record centre) {
    if ("PoliticalParty".equals(label)) {
      return "POLITICAL_PARTY";
    }
    String entityType = textOrNull(centre.get("entityType"));
    return entityType == null || entityType.isBlank() ? "DONOR" : entityType;
  }

  /**
   * Connections summary: for a donor, every recipient of its registered donations
   * (politicians and parties); for a party, the affiliated politicians.
   */
  private List<EntityConnection> connectionsOf(Session session, String nodeId, String label) {
    String cypher =
        "PoliticalParty".equals(label)
            ? """
            MATCH (p:Politician)-[:AFFILIATED_WITH]->(:PoliticalParty {id: $id})
            RETURN DISTINCT p.id AS id, p.name AS name,
                   'POLITICIAN' AS entityType, 'party_affiliation' AS relationshipType
            """
            : """
            MATCH (d:Donor {id: $id})-[:FROM_DONOR]->(:Donation)-[:TO_RECIPIENT]->(r)
            RETURN DISTINCT r.id AS id, r.name AS name,
                   CASE WHEN r:PoliticalParty THEN 'POLITICAL_PARTY'
                        ELSE 'POLITICIAN' END AS entityType,
                   'donation' AS relationshipType
            """;
    List<EntityConnection> connections = new ArrayList<>();
    session
        .run(cypher, Map.of("id", nodeId))
        .list()
        .forEach(
            record -> {
              EntityConnection connection = new EntityConnection();
              connection.setEntityId(record.get("id").asString());
              connection.setEntityName(textOrNull(record.get("name")));
              connection.setEntityType(record.get("entityType").asString());
              connection.setRelationshipType(record.get("relationshipType").asString());
              connections.add(connection);
            });
    return connections;
  }
}