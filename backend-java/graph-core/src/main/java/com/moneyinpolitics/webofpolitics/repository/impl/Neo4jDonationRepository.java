package com.moneyinpolitics.webofpolitics.repository.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Session;
import org.neo4j.driver.Value;
import org.springframework.stereotype.Repository;

import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.DonationRecord;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;
import com.moneyinpolitics.webofpolitics.repository.DonationRepository;

import static com.moneyinpolitics.webofpolitics.repository.impl.Neo4jSupport.dateValue;
import static com.moneyinpolitics.webofpolitics.repository.impl.Neo4jSupport.decimalValue;
import static com.moneyinpolitics.webofpolitics.repository.impl.Neo4jSupport.text;

/**
 * Neo4j-backed donation repository (Story 1.1, FR-2).
 *
 * <p>Every read unions the two donation paths a politician can receive through:
 * <ol>
 *   <li>direct: {@code (:Politician)<-[:TO_RECIPIENT]-(:Donation)<-[:FROM_DONOR]-(:Donor)}</li>
 *   <li>party attribution: {@code (:Politician)-[:AFFILIATED_WITH]->(:PoliticalParty)
 *       <-[:TO_RECIPIENT]-(:Donation)<-[:FROM_DONOR]-(:Donor)}</li>
 * </ol>
 */
@Repository
public class Neo4jDonationRepository implements DonationRepository {

    /**
     * Shared row projection for both paths, wrapped in a subquery: Neo4j 5
     * ends a query at UNION, so the unioned rows must be yielded from a
     * CALL {} block before further clauses can consume them.
     *
     * <p>UNION (not UNION ALL) so a row never double-counts; direct rows
     * carry viaParty=null, party rows the party name, so the two paths
     * cannot produce identical rows.
     */
    private static final String DONATION_ROWS = """
            CALL {
              MATCH (p:Politician {id: $id})<-[:TO_RECIPIENT]-(d:Donation)<-[:FROM_DONOR]-(donor:Donor)
              RETURN d.ecRef AS donationId, donor.id AS donorId, donor.name AS donorName,
                     donor.entityType AS entityType, donor.donorStatus AS donorStatus,
                     d.amount AS amount, d.dateReceived AS date, d.accountingUnit AS accountingUnit,
                     d.fetchedAt AS fetchedAt,
                     null AS viaParty, 'politician' AS recipientType, d.source AS source
              UNION
              MATCH (p:Politician {id: $id})-[:AFFILIATED_WITH]->(party:PoliticalParty)
                    <-[:TO_RECIPIENT]-(d:Donation)<-[:FROM_DONOR]-(donor:Donor)
              RETURN d.ecRef AS donationId, donor.id AS donorId, donor.name AS donorName,
                     donor.entityType AS entityType, donor.donorStatus AS donorStatus,
                     d.amount AS amount, d.dateReceived AS date, d.accountingUnit AS accountingUnit,
                     d.fetchedAt AS fetchedAt,
                     party.name AS viaParty, 'party' AS recipientType, d.source AS source
            }
            """;

    private final Driver driver;

    public Neo4jDonationRepository(Driver driver) {
        this.driver = driver;
    }

    @Override
    public DonationOverview getDonationOverview(String politicianId) {
        String cypher = """
                %s
                WITH collect({amount: amount, donorId: donorId, date: date, fetchedAt: fetchedAt}) AS rows
                UNWIND rows AS r
                WITH rows, collect(DISTINCT r.donorId) AS donorIds
                UNWIND rows AS row
                RETURN reduce(sum = 0.0, x IN rows | sum + coalesce(x.amount, 0.0)) AS total,
                       size(donorIds) AS uniqueDonors,
                       min(row.date) AS firstDate,
                       max(row.date) AS lastDate,
                       toString(max(row.fetchedAt)) AS fetchedAt
                """.formatted(DONATION_ROWS);
        try (Session session = driver.session()) {
            Record record = session.run(cypher, Map.of("id", politicianId)).single();
            DonationOverview overview = new DonationOverview();
            overview.setTotalDonationsReceived(BigDecimal.valueOf(record.get("total").asDouble()));
            overview.setUniqueDonorCount((int) record.get("uniqueDonors").asLong());
            overview.setFirstDonationDate(dateValue(record.get("firstDate")));
            overview.setLastDonationDate(dateValue(record.get("lastDate")));
            Value fetchedAt = record.get("fetchedAt");
            if (!fetchedAt.isNull()) {
                // Seed fetch timestamp rendered as ISO-8601 by Cypher; show the date only.
                String iso = fetchedAt.asString();
                if (iso != null && iso.length() >= 10) {
                    overview.setDataFetchedAt(java.time.LocalDate.parse(iso.substring(0, 10)));
                }
            }
            return overview;
        }
    }

    @Override
    public List<TopDonor> getTopDonorsForPolitician(String politicianId, int limit) {
        String cypher = """
                %s
                WITH donorId, donorName, entityType, donorStatus, amount, date
                ORDER BY date DESC
                WITH donorId, donorName, entityType, donorStatus,
                     sum(amount) AS totalAmount,
                     max(date) AS lastDate,
                     count(*) AS donationCount
                RETURN donorId, donorName, entityType, donorStatus, totalAmount, lastDate, donationCount
                ORDER BY totalAmount DESC, donorId ASC
                LIMIT $limit
                """.formatted(DONATION_ROWS);
        try (Session session = driver.session()) {
            List<TopDonor> donors = new ArrayList<>();
            for (Record record : session.run(cypher, Map.of("id", politicianId, "limit", (long) limit)).list()) {
                TopDonor donor = new TopDonor();
                donor.setDonorId(text(record.get("donorId")));
                donor.setDonorName(text(record.get("donorName")));
                donor.setEntityType(text(record.get("entityType")));
                donor.setDonorStatus(text(record.get("donorStatus")));
                donor.setTotalAmount(decimalValue(record.get("totalAmount")));
                donor.setDonationCount((int) record.get("donationCount").asLong());
                donor.setLastDonationDate(dateValue(record.get("lastDate")));
                donors.add(donor);
            }
            return donors;
        }
    }

    @Override
    public List<DonationRecord> getAllDonationsForPolitician(String politicianId, int pageNum, int pageSize) {
        String cypher = """
                %s
                WITH donationId, donorId, donorName, entityType, donorStatus, amount, date,
                     accountingUnit, viaParty, recipientType, source
                ORDER BY date DESC, donationId ASC
                SKIP $skip LIMIT $pageSize
                RETURN donationId, donorId, donorName, entityType, donorStatus, amount, date,
                       accountingUnit, viaParty, recipientType, source
                """.formatted(DONATION_ROWS);
        try (Session session = driver.session()) {
            List<DonationRecord> records = new ArrayList<>();
            for (Record record : session.run(cypher, Map.of(
                    "id", politicianId,
                    "skip", (long) (pageNum - 1) * pageSize,
                    "pageSize", (long) pageSize)).list()) {
                DonationRecord donation = new DonationRecord();
                donation.setDonationId(text(record.get("donationId")));
                donation.setDonorId(text(record.get("donorId")));
                donation.setDonorName(text(record.get("donorName")));
                donation.setEntityType(text(record.get("entityType")));
                donation.setDonorStatus(text(record.get("donorStatus")));
                donation.setAmount(decimalValue(record.get("amount")));
                donation.setDate(dateValue(record.get("date")));
                donation.setAccountingUnit(text(record.get("accountingUnit")));
                donation.setViaParty(text(record.get("viaParty")));
                donation.setRecipientType(text(record.get("recipientType")));
                donation.setSource(text(record.get("source")));
                records.add(donation);
            }
            return records;
        }
    }

    @Override
    public long countAllDonationsForPolitician(String politicianId) {
        String cypher = """
                %s
                RETURN count(donationId) AS total
                """.formatted(DONATION_ROWS);
        try (Session session = driver.session()) {
            return session.run(cypher, Map.of("id", politicianId)).single().get("total").asLong();
        }
    }
}