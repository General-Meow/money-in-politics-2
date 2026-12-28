package com.moneyinpolitics.webofpolitics.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.RelationshipPath;
import com.moneyinpolitics.webofpolitics.model.GraphData;
import com.moneyinpolitics.webofpolitics.service.GraphService;

/**
 * Exploration graph service (Stories 2.1 and 2.3).
 *
 * <p>Returns the centre entity plus its immediate neighbours for exploration,
 * and finds collapsed paths between entities for the pathfinding tool.
 * Donation edges carry the donation date so the exploration timeline can
 * filter them; undated edges (party affiliation) carry a null start date.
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

    @Override
    public List<GraphData.NodeData> searchEntities(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        try (Session session = driver.session()) {
            return session.run("""
                    MATCH (n)
                    WHERE (n:Politician OR n:PoliticalParty OR n:Donor)
                      AND toLower(n.name) CONTAINS toLower($q)
                    RETURN n.id AS id, n.name AS name,
                           CASE WHEN n:Politician THEN 'POLITICIAN'
                                WHEN n:PoliticalParty THEN 'POLITICAL_PARTY'
                                ELSE coalesce(n.entityType, 'DONOR') END AS entityType
                    ORDER BY name
                    LIMIT 10
                    """, Map.of("q", query.trim()))
                    .list()
                    .stream()
                    .map(record -> new GraphData.NodeData(
                            record.get("id").asString(),
                            record.get("name").asString(),
                            record.get("entityType").asString()))
                    .toList();
        }
    }

    @Override
    public RelationshipPath findPaths(String sourceId, String targetId, int hopLimit) {
        if (sourceId == null || sourceId.trim().isEmpty()
                || targetId == null || targetId.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "source and target are required");
        }
        if (hopLimit < 1 || hopLimit > 10) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hopLimit must be between 1 and 10");
        }
        String source = sourceId.trim();
        String target = targetId.trim();
        if (source.equals(target)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "source and target must differ");
        }

        try (Session session = driver.session()) {
            Map<String, String> sourceCentre = findCentre(session, source);
            if (sourceCentre == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found: " + source);
            }
            Map<String, String> targetCentre = findCentre(session, target);
            if (targetCentre == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Entity not found: " + target);
            }

            RelationshipPath result = new RelationshipPath();
            result.setSourceId(source);
            result.setSourceName(sourceCentre.get("name"));
            result.setTargetId(target);
            result.setTargetName(targetCentre.get("name"));
            result.setHopLimit(hopLimit);

            // A physical path may traverse Donation nodes; each collapse turns
            // two physical hops into one effective hop, so search to 2x the
            // limit. Labels and dates are projected in Cypher so the Java side
            // only handles plain maps.
            int physicalLimit = 2 * hopLimit;
            String cypher = """
                    MATCH path = (a)-[r*1..%d]-(b)
                    WHERE a.id = $source AND b.id = $target
                    RETURN [n IN nodes(path) |
                              {id: coalesce(n.id, n.ecRef),
                               name: coalesce(n.name, n.ecRef, n.id),
                               entityType: CASE WHEN n:Politician THEN 'POLITICIAN'
                                                WHEN n:PoliticalParty THEN 'POLITICAL_PARTY'
                                                ELSE coalesce(n.entityType, 'DONOR') END,
                               isDonation: n:Donation,
                               date: n.dateReceived}] AS pathNodes,
                           [rel IN relationships(path) | type(rel)] AS pathTypes
                    LIMIT 200
                    """.formatted(physicalLimit);

            List<RelationshipPath.Path> paths = new ArrayList<>();
            java.util.Set<String> seen = new java.util.HashSet<>();
            for (Record record : session.run(cypher, Map.of("source", source, "target", target)).list()) {
                RelationshipPath.Path path = collapsePath(record);
                if (path != null && path.getHops() <= hopLimit && seen.add(pathKey(path))) {
                    paths.add(path);
                }
            }
            paths.sort((x, y) -> {
                int byHops = Integer.compare(x.getHops(), y.getHops());
                if (byHops != 0) return byHops;
                return pathKey(x).compareTo(pathKey(y));
            });
            if (paths.size() > 20) {
                paths = new ArrayList<>(paths.subList(0, 20));
            }
            result.setPaths(paths);

            long searched = session.run("""
                    MATCH (a {id: $source})-[*1..%d]-(x)
                    RETURN count(DISTINCT x) AS total
                    """.formatted(physicalLimit), Map.of("source", source))
                    .single().get("total").asLong();
            result.setTotalEntitiesSearched(searched);

            if (paths.isEmpty()) {
                result.setSuggestions(List.of(
                        "Try increasing the hop limit.",
                        "Both entities may connect through a shared politician or party — open each profile and compare their connections.",
                        "Check the entity-type filter: connections of other types are hidden."));
            }
            return result;
        }
    }

    private String pathKey(RelationshipPath.Path path) {
        StringBuilder key = new StringBuilder();
        for (RelationshipPath.PathNode node : path.getNodes()) {
            key.append(node.getId()).append('|');
        }
        return key.toString();
    }

    /**
     * Collapse one physical Neo4j path (projected as plain maps by Cypher): a
     * {@code Donation} node between two edges becomes a single "donation" edge
     * dated by the donation's receipt date, and does not count as a hop.
     */
    @SuppressWarnings("unchecked")
    private RelationshipPath.Path collapsePath(Record record) {
        List<Map<String, Object>> physicalNodes =
                (List<Map<String, Object>>) (List<?>) record.get("pathNodes")
                        .asList(value -> (Map<String, Object>) value.asMap());
        List<String> physicalTypes = record.get("pathTypes").asList(value -> value.asString());
        if (physicalNodes.size() != physicalTypes.size() + 1) {
            return null;
        }

        RelationshipPath.Path path = new RelationshipPath.Path();
        List<RelationshipPath.PathNode> nodes = path.getNodes();
        List<RelationshipPath.PathEdge> edges = path.getEdges();
        nodes.add(toPathNode(physicalNodes.get(0)));

        LocalDate pendingDonationDate = null;
        boolean donationPending = false;
        for (int i = 0; i < physicalTypes.size(); i++) {
            Map<String, Object> next = physicalNodes.get(i + 1);
            if (Boolean.TRUE.equals(next.get("isDonation"))) {
                // Merge this edge with the next into one donation edge.
                if (!donationPending) {
                    donationPending = true;
                    Object date = next.get("date");
                    pendingDonationDate = date == null ? null : LocalDate.parse(String.valueOf(date));
                }
                continue;
            }
            if (donationPending) {
                edges.add(new RelationshipPath.PathEdge("donation", pendingDonationDate));
                donationPending = false;
                pendingDonationDate = null;
            } else {
                edges.add(new RelationshipPath.PathEdge(physicalTypes.get(i), null));
            }
            nodes.add(toPathNode(next));
        }
        if (donationPending) {
            // Path ends on a donation node, which entity endpoints never do;
            // drop the malformed path rather than trim it into a lie.
            return null;
        }
        path.setHops(edges.size());
        return path;
    }

    private RelationshipPath.PathNode toPathNode(Map<String, Object> node) {
        String id = String.valueOf(node.getOrDefault("id", "?"));
        String name = String.valueOf(node.getOrDefault("name", id));
        String entityType = String.valueOf(node.getOrDefault("entityType", "DONOR"));
        return new RelationshipPath.PathNode(id, name, entityType);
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
