package com.moneyinpolitics.webofpolitics.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.moneyinpolitics.webofpolitics.dto.PoliticianSummary;
import com.moneyinpolitics.webofpolitics.dto.VotingRecord;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import com.moneyinpolitics.webofpolitics.repository.PoliticianRepository;
import com.moneyinpolitics.webofpolitics.service.VotingService;

/**
 * Voting service implementation (Story 3.1, FR-9): reads the division votes
 * seeded by {@code SeedLoader} from the Commons Votes API, newest first.
 */
@Service
public class VotingServiceImpl implements VotingService {

    private final PoliticianRepository politicianRepository;
    private final Driver driver;

    public VotingServiceImpl(PoliticianRepository politicianRepository, Driver driver) {
        this.politicianRepository = politicianRepository;
        this.driver = driver;
    }

    @Override
    public VotingRecordResponse getVotingRecord(String politicianId) {
        PoliticianSummary summary = politicianRepository.findById(politicianId);
        if (summary == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Politician not found: " + politicianId);
        }
        List<VotingRecord> records = new ArrayList<>();
        TreeSet<String> topics = new TreeSet<>();
        LocalDate fetchedAt = null;
        try (Session session = driver.session()) {
            var result = session.run("""
                    MATCH (p:Politician {id: $id})-[:VOTED_IN]->(v:Vote)
                    RETURN v.divisionId AS divisionId, v.title AS title, v.topic AS topic,
                           v.outcome AS outcome, v.voteDate AS voteDate,
                           toString(max(v.fetchedAt)) AS fetchedAt
                    ORDER BY v.voteDate DESC, v.divisionId DESC
                    """, Map.of("id", politicianId));
            while (result.hasNext()) {
                var rec = result.next();
                VotingRecord record = new VotingRecord();
                record.setDivisionId(rec.get("divisionId").asLong());
                record.setTitle(text(rec.get("title")));
                record.setTopic(text(rec.get("topic")));
                record.setOutcome(text(rec.get("outcome")));
                record.setVoteDate(rec.get("voteDate").isNull() ? null : rec.get("voteDate").asLocalDate());
                records.add(record);
                if (record.getTopic() != null) {
                    topics.add(record.getTopic());
                }
                if (fetchedAt == null && !rec.get("fetchedAt").isNull()) {
                    // Same pattern as the donation overview: the datetime is
                    // stringified in Cypher and the date part parsed here.
                    String iso = rec.get("fetchedAt").asString();
                    fetchedAt = LocalDate.parse(iso.substring(0, 10));
                }
            }
        }
        VotingRecordResponse response = new VotingRecordResponse();
        response.setPoliticianId(politicianId);
        response.setPoliticianName(summary.getName());
        response.setRecords(records);
        response.setTopics(new ArrayList<>(topics));
        response.setTotal(records.size());
        response.setDataFetchedAt(fetchedAt);
        return response;
    }

    private static String text(Value value) {
        return value == null || value.isNull() ? null : value.asString();
    }
}
