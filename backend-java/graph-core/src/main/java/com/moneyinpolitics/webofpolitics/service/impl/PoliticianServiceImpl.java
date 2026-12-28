package com.moneyinpolitics.webofpolitics.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.ConnectionGraphData;
import com.moneyinpolitics.webofpolitics.dto.DonationRecord;
import com.moneyinpolitics.webofpolitics.dto.DonationsPage;
import com.moneyinpolitics.webofpolitics.dto.EntitySummary;
import com.moneyinpolitics.webofpolitics.dto.NodeData;
import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.model.PoliticianDetail;
import com.moneyinpolitics.webofpolitics.repository.DonationRepository;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import com.moneyinpolitics.webofpolitics.service.PoliticianService;

/**
 * Politician service implementation (Story 1.1): search and detail with
 * donation overview. Donation figures cover direct donations and donations
 * received via affiliated parties (see {@link DonationRepository}).
 */
@Service
public class PoliticianServiceImpl implements PoliticianService {

    /** FR-2 pagination contract: full list pages at 10–20 items per page. */
    public static final int MIN_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 20;
    public static final int DEFAULT_PAGE_SIZE = 15;
    public static final int TOP_DONORS_LIMIT = 10;

    private final PoliticianRepository politicianRepository;
    private final DonationRepository donationRepository;
    private final Driver driver;

    public PoliticianServiceImpl(PoliticianRepository politicianRepository,
                                 DonationRepository donationRepository,
                                 Driver driver) {
        this.politicianRepository = politicianRepository;
        this.donationRepository = donationRepository;
        this.driver = driver;
    }

    @Override
    public List<PoliticianSummary> searchByQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return List.of();
        }
        return politicianRepository.findByPartialNameOrConstituency(query.trim());
    }

    @Override
    public PoliticianDetail getDetails(String id) {
        PoliticianSummary summary = requirePolitician(id);
        var overview = donationRepository.getDonationOverview(id);
        PoliticianDetail detail = new PoliticianDetail();
        detail.setId(summary.getId());
        detail.setSummary(summary);
        detail.setTotalDonationsReceived(overview.getTotalDonationsReceived());
        detail.setUniqueDonorCount(overview.getUniqueDonorCount());
        detail.setFirstDonationDate(overview.getFirstDonationDate());
        detail.setLastDonationDate(overview.getLastDonationDate());
        detail.setDataFetchedAt(overview.getDataFetchedAt());
        detail.setTopDonors(donationRepository.getTopDonorsForPolitician(id, TOP_DONORS_LIMIT));
        return detail;
    }

    @Override
    public DonationsPage getDonationsPage(String id, int page, int size) {
        requirePolitician(id);
        int safePage = Math.max(1, page);
        int safeSize = Math.min(Math.max(size, MIN_PAGE_SIZE), MAX_PAGE_SIZE);
        long total = donationRepository.countAllDonationsForPolitician(id);
        int offset = (safePage - 1) * safeSize;
        List<DonationRecord> donations =
                offset >= total
                        ? List.of()
                        : donationRepository.getAllDonationsForPolitician(id, safePage, safeSize);
        return new DonationsPage(donations, total, safePage, safeSize);
    }

    @Override
    public List<EntitySummary> getConnections(String id) {
        requirePolitician(id);
        List<EntitySummary> connections = new ArrayList<>();
        for (TopDonor donor : donationRepository.getTopDonorsForPolitician(id, TOP_DONORS_LIMIT)) {
            EntitySummary summary = new EntitySummary();
            summary.setId(donor.getDonorId());
            summary.setName(donor.getDonorName());
            summary.setEntityType(donor.getEntityType());
            summary.setRelationshipType("donor");
            connections.add(summary);
        }
        if (driver != null) {
            // Family ties (FR-3 blue category). The 1.1 seed creates no
            // FAMILY_TIE edges, so this returns nothing until such edges exist;
            // it is queried generically rather than assumed absent.
            try (Session session = driver.session()) {
                session.run("""
                        MATCH (p:Politician {id: $id})-[:FAMILY_TIE]->(other)
                        RETURN other.id AS id, other.name AS name,
                               CASE WHEN 'Individual' IN labels(other) THEN 'INDIVIDUAL'
                                    ELSE coalesce(other.entityType, 'INDIVIDUAL') END AS entityType
                        """, java.util.Map.of("id", id))
                        .list()
                        .forEach(record -> {
                            if (record.get("id").isNull() || record.get("name").isNull()) {
                                return;
                            }
                            EntitySummary summary = new EntitySummary();
                            summary.setId(record.get("id").asString());
                            summary.setName(record.get("name").asString());
                            summary.setEntityType(record.get("entityType").asString());
                            summary.setRelationshipType("family");
                            connections.add(summary);
                        });
            }
            try (Session session = driver.session()) {
                session.run("""
                        MATCH (p:Politician {id: $id})-[:AFFILIATED_WITH]->(party:PoliticalParty)
                        RETURN party.id AS id, party.name AS name
                        """, java.util.Map.of("id", id))
                        .list()
                        .forEach(record -> {
                            EntitySummary summary = new EntitySummary();
                            summary.setId(record.get("id").asString());
                            summary.setName(record.get("name").asString());
                            summary.setEntityType("POLITICAL_PARTY");
                            summary.setRelationshipType("party_affiliation");
                            connections.add(summary);
                        });
            }
        }
        return connections;
    }

    @Override
    public ConnectionGraphData getQuickConnectionGraph(String id) {
        requirePolitician(id);
        ConnectionGraphData data = new ConnectionGraphData();
        data.setCenterNodeId(id);
        data.setCenterEntityName(politicianRepository.findById(id).getName());
        // All immediate connections (top donors, family ties, party) — the
        // mobile view slices the first five; the desktop graph needs the
        // full set so pan/zoom can apply when there are >10 connections.
        List<EntitySummary> connections = getConnections(id);
        for (int i = 0; i < connections.size(); i++) {
            EntitySummary connection = connections.get(i);
            NodeData node = new NodeData();
            node.setEntityId(connection.getId());
            node.setName(connection.getName());
            node.setEntityType(connection.getEntityType());
            node.setRelationshipType(connection.getRelationshipType());
            node.setPriority(i + 1);
            data.addImmediateConnection(node);
        }
        return data;
    }

    private PoliticianSummary requirePolitician(String id) {
        PoliticianSummary summary = politicianRepository.findById(id);
        if (summary == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Politician not found: " + id);
        }
        return summary;
    }
}