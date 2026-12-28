package com.moneyinpolitics.webofpolitics.service.impl;

import java.util.LinkedHashMap;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.model.GraphData;
import com.moneyinpolitics.webofpolitics.service.GraphService;

/**
 * Exploration graph service (Story 2.1).
 *
 * <p>Returns the centre entity plus its immediate neighbours. Donation
 * edges carry the donation date so the exploration timeline can filter
 * them; undated edges (party affiliation) carry a null start date.
 */
@Service
public class GraphServiceImpl implements GraphService {

    private final Driver driver;

    public GraphServiceImpl(Driver driver) {
        this.driver = driver;
    }

    @Override
    public GraphData exploreGraph(String centerNodeId) {
        if (centerNodeId == null || centerNodeId.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "centerNodeId is required");
        }
        String id = centerNodeId.trim();
        try (Session session = driver.session()) {
            Map<String, String> centre = findCentre(session, id);
            if (centre == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found: " + id);
            }

            GraphData data = new GraphData();
            data.setCenterNodeId(id);
            data.setCenterEntityName(centre.get("name"));
            data.addNode(new GraphData.NodeData(id, centre.get("name"), centre.get("entityType")));

            Map<String, GraphData.NodeData> nodes = new LinkedHashMap<>();
            nodes.put(id, data.getNodes().get(0));

            // Donation edges: donor -> centre, dated by the donor's earliest
            // donation to the centre (Cypher groups on the non-aggregated keys).
            session.run("""
                    MATCH (d:Donor)-[:FROM_DONOR]->(don:Donation)-[:TO_RECIPIENT]->(c)
                    WHERE c.id = $id
                    RETURN d.id AS id, d.name AS name,
                           coalesce(d.entityType, 'DONOR') AS entityType,
                           min(don.dateReceived) AS firstDate
                    """, Map.of("id", id))
                    .list()
                    .forEach(record -> {
                        String donorId = record.get("id").asString();
                        nodes.putIfAbsent(donorId, new GraphData.NodeData(
                                donorId, record.get("name").asString(), record.get("entityType").asString()));
                        data.addEdge(new GraphData.EdgeData(
                                donorId, id, "donation",
                                record.get("firstDate").isNull() ? null : record.get("firstDate").asLocalDate()));
                    });

            // Party affiliation edges: undated (current relationship).
            session.run("""
                    MATCH (c {id: $id})-[:AFFILIATED_WITH]->(p:PoliticalParty)
                    RETURN p.id AS id, p.name AS name
                    """, Map.of("id", id))
                    .list()
                    .forEach(record -> {
                        String partyId = record.get("id").asString();
                        nodes.putIfAbsent(partyId, new GraphData.NodeData(
                                partyId, record.get("name").asString(), "POLITICAL_PARTY"));
                        data.addEdge(new GraphData.EdgeData(id, partyId, "party_affiliation", null));
                    });

            data.setNodes(new java.util.ArrayList<>(nodes.values()));
            return data;
        }
    }

    private Map<String, String> findCentre(Session session, String id) {
        var records = session.run("""
                MATCH (n)
                WHERE n.id = $id AND (n:Politician OR n:PoliticalParty OR n:Donor)
                RETURN n.id AS id, n.name AS name,
                       CASE WHEN n:Politician THEN 'POLITICIAN'
                            WHEN n:PoliticalParty THEN 'POLITICAL_PARTY'
                            ELSE coalesce(n.entityType, 'DONOR') END AS entityType
                LIMIT 1
                """, Map.of("id", id)).list();
        if (records.isEmpty()) {
            return null;
        }
        var record = records.get(0);
        Map<String, String> centre = new LinkedHashMap<>();
        centre.put("name", record.get("name").isNull() ? id : record.get("name").asString());
        centre.put("entityType", record.get("entityType").asString());
        return centre;
    }
}
