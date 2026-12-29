package com.moneyinpolitics.webofpolitics.seed;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Real-data seed loader (Story 1.1, FR-1).
 *
 * <p>Loads a small set of real UK MPs from parliament.uk member data and
 * registered donations from the Electoral Commission donations register
 * (official sources only, INV-2), storing source attribution and fetch date
 * per record. Re-runnable: every write MERGEs on a stable key, so running
 * against a populated graph updates rather than duplicates.
 *
 * <p>Donation recipients follow the settled mapping: EC register donations
 * go to parties or to specific MPs; party donations surface in affiliated
 * MPs' overviews via the AFFILIATED_WITH relationship (built here from the
 * Members API party name, normalised against the registered party name).
 */
@Component
public class SeedLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedLoader.class);

    private final SeedProperties properties;
    private final ParliamentMembersClient membersClient;
    private final EcDonationsClient ecClient;
    private final CommonsVotesClient votesClient;
    private final SeedGraphRepository graph;

    public SeedLoader(SeedProperties properties, ParliamentMembersClient membersClient,
                      EcDonationsClient ecClient, CommonsVotesClient votesClient,
                      SeedGraphRepository graph) {
        this.properties = properties;
        this.membersClient = membersClient;
        this.ecClient = ecClient;
        this.votesClient = votesClient;
        this.graph = graph;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isEnabled()) {
            log.info("Seed loader disabled (app.seed.enabled=false)");
            return;
        }
        try {
            load();
        } catch (Exception e) {
            // A seed failure must not brick the API, but it must be loud.
            log.error("Seed loader failed — the graph may be incomplete: {}", e.getMessage(), e);
        }
    }

    /** Result counters, exposed for tests and logging. */
    public record SeedResult(int politicians, int parties, int donations, int votes,
                             List<String> unresolved) {
    }

    public SeedResult load() throws Exception {
        Instant fetchedAt = Instant.now();
        graph.ensureConstraints();

        // 1. MPs from parliament.uk member data.
        Map<String, ParliamentMembersClient.MemberRecord> resolved = new LinkedHashMap<>();
        List<String> unresolved = new java.util.ArrayList<>();
        for (String name : properties.getMpNames()) {
            ParliamentMembersClient.MemberRecord member = membersClient.searchBestMatch(name);
            if (member == null) {
                log.warn("Seed: no Members API match for '{}'", name);
                unresolved.add(name);
                continue;
            }
            String politicianId = "mp-" + member.memberId();
            graph.upsertPolitician(politicianId, member.name(), member.role(), member.constituency(),
                    member.party(), member.jurisdiction(), fetchedAt);
            resolved.put(member.name(), member);
        }
        log.info("Seed: resolved {}/{} MPs from parliament.uk member data", resolved.size(), properties.getMpNames().size());

        // 2. Parties (registered names) + affiliation edges.
        for (String partyName : properties.getPartyNames()) {
            graph.upsertParty(SeedGraphRepository.partyId(partyName), partyName, fetchedAt);
        }
        for (ParliamentMembersClient.MemberRecord member : resolved.values()) {
            for (String partyName : properties.getPartyNames()) {
                if (normaliseParty(member.party()).equals(normaliseParty(partyName))) {
                    graph.affiliatePoliticianToParty("mp-" + member.memberId(), SeedGraphRepository.partyId(partyName));
                }
            }
        }

        // 3. Registered donations from the Electoral Commission.
        int donations = 0;
        for (ParliamentMembersClient.MemberRecord member : resolved.values()) {
            donations += loadDirectDonationsForMp(member, fetchedAt);
        }
        for (String partyName : properties.getPartyNames()) {
            donations += loadPartyDonations(partyName, fetchedAt);
        }
        log.info("Seed: loaded {} registered donations from the Electoral Commission", donations);

        // 4. Division votes from the Commons Votes API (Story 3.1, FR-9).
        int votes = 0;
        for (ParliamentMembersClient.MemberRecord member : resolved.values()) {
            votes += loadVotesForMp(member, fetchedAt);
        }
        log.info("Seed: loaded {} division votes from the Commons Votes API", votes);

        SeedResult result = new SeedResult(resolved.size(), properties.getPartyNames().size(),
                donations, votes, unresolved);
        log.info("Seed complete: {} politicians, {} parties, {} donations, {} votes, {} unresolved",
                result.politicians(), result.parties(), result.donations(), result.votes(), unresolved);
        return result;
    }

    /**
     * Division votes for one MP from the Commons Votes API, newest first,
     * topic-classified at seed time. A failure for one MP is logged and
     * skipped — voting data is additive and must not lose the donation seed.
     */
    private int loadVotesForMp(ParliamentMembersClient.MemberRecord member, Instant fetchedAt) {
        try {
            List<CommonsVotesClient.MemberVote> votes = votesClient.fetchMemberVotes(member.memberId());
            int count = 0;
            for (CommonsVotesClient.MemberVote vote : votes) {
                graph.upsertVote("mp-" + member.memberId(), member.memberId(), vote.divisionId(),
                        vote.title(), VoteTopics.classify(vote.title()), vote.outcome(),
                        vote.date(), fetchedAt);
                count++;
            }
            return count;
        } catch (Exception e) {
            log.warn("Seed: Commons Votes API failed for member {}: {}", member.memberId(), e.getMessage());
            return 0;
        }
    }

    /**
     * Donations registered against this MP personally (RegulatedDoneeType = MP).
     *
     * <p>The register endpoint returns its complete result set regardless of
     * the requested row count, so rows are consumed in date order and the
     * loop stops once {@code donationsPerRecipient} genuine matches are found
     * (most recent first, single request per MP).
     */
    private int loadDirectDonationsForMp(ParliamentMembersClient.MemberRecord member, Instant fetchedAt)
            throws Exception {
        int limit = properties.getDonationsPerRecipient();
        List<EcDonationsClient.EcDonation> rows =
                ecClient.fetch("\"" + member.name() + "\"", limit * 2);
        int count = 0;
        for (EcDonationsClient.EcDonation row : rows) {
            if (count >= limit) break;
            if (!EcDonationsClient.DONEE_TYPE_MP.equals(row.recipientType())) continue;
            if (!member.name().equalsIgnoreCase(nullToEmpty(row.recipientName()).trim())) continue;
            upsertDonation(row, "Politician", "mp-" + member.memberId(), "politician", fetchedAt);
            count++;
        }
        return count;
    }

    /**
     * Donations registered against this party (RegulatedEntityType = Political Party).
     * Consumed most-recent-first with an early stop, see {@link #loadDirectDonationsForMp}.
     */
    private int loadPartyDonations(String partyName, Instant fetchedAt) throws Exception {
        int limit = properties.getDonationsPerRecipient();
        List<EcDonationsClient.EcDonation> rows =
                ecClient.fetch("\"" + partyName + "\"", limit);
        int count = 0;
        for (EcDonationsClient.EcDonation row : rows) {
            if (count >= limit) break;
            if (!EcDonationsClient.DONEE_TYPE_POLITICAL_PARTY.equals(row.recipientEntityType())) continue;
            if (!partyName.equalsIgnoreCase(nullToEmpty(row.recipientName()).trim())) continue;
            upsertDonation(row, "PoliticalParty", SeedGraphRepository.partyId(partyName), "party", fetchedAt);
            count++;
        }
        return count;
    }

    private void upsertDonation(EcDonationsClient.EcDonation row, String recipientLabel,
                                String recipientId, String recipientType, Instant fetchedAt) {
        String donorId = SeedGraphRepository.donorId(row.donorId(), row.donorName());
        graph.upsertDonation(
                row.ecRef(), donorId, nullToEmpty(row.donorName()).trim(),
                SeedGraphRepository.mapEntityType(row.donorStatus()),
                row.donorStatus(), recipientLabel, recipientId,
                row.amount() == null ? 0.0 : row.amount().doubleValue(),
                row.acceptedDate(), row.accountingUnit(), recipientType, fetchedAt);
    }

    /**
     * Normalise a party name for affiliation matching:
     * "Labour (Co-op)" -> "labour", "Labour Party" -> "labour",
     * "Liberal Democrats" -> "liberal democrats".
     */
    static String normaliseParty(String party) {
        if (party == null) return "";
        String s = party.toLowerCase(Locale.ROOT)
                .replaceAll("\\(.*?\\)", "")
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (s.endsWith(" party")) s = s.substring(0, s.length() - " party".length()).trim();
        return s;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}