package com.moneyinpolitics.webofpolitics.seed;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;

/**
 * Client for the Commons Votes API (Open Parliament Licence, Story 3.1).
 *
 * <p>Fetches the divisions a member has voted in, newest first. The API caps
 * a page at 25 records regardless of {@code take} (verified live
 * 2026-12-28), so history deeper than one page is read with {@code skip}
 * pagination until {@code maxVotes} records are collected.
 *
 * <p>Outcome mapping: {@code MemberVotedAye} -&gt; AYE, else
 * {@code MemberVotedNo} -&gt; NO, else ABSENT (the API publishes no absence
 * reasons). The division title carries the bill/act name used for topic
 * classification (see {@link VoteTopics}).
 */
@Component
public class CommonsVotesClient {

    /** The API serves at most 25 records per page. */
    static final int PAGE_SIZE = 25;

    public static final String OUTCOME_AYE = "AYE";
    public static final String OUTCOME_NO = "NO";
    public static final String OUTCOME_ABSENT = "ABSENT";

    private final SeedProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient http;

    public CommonsVotesClient(SeedProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.getHttpTimeoutSeconds()))
                .build();
    }

    /** One division vote by a member. */
    public record MemberVote(
            long memberId,
            long divisionId,
            LocalDate date,
            String title,
            String outcome) {
    }

    /** Fetch up to {@code maxVotes} of a member's division votes, newest first. */
    public List<MemberVote> fetchMemberVotes(long memberId) throws Exception {
        return fetchMemberVotes(memberId, properties.getMaxVotesPerMp());
    }

    public List<MemberVote> fetchMemberVotes(long memberId, int maxVotes) throws Exception {
        List<MemberVote> votes = new ArrayList<>();
        int skip = 0;
        while (votes.size() < maxVotes) {
            String url = properties.getVotesApiUrl()
                    + "?memberId=" + memberId
                    + "&skip=" + skip
                    + "&take=" + PAGE_SIZE;
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(properties.getHttpTimeoutSeconds()))
                    .GET()
                    .build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IllegalStateException("Commons Votes API returned HTTP " + response.statusCode()
                        + " for memberId " + memberId);
            }
            JsonNode items = objectMapper.readTree(response.body());
            if (!items.isArray() || items.isEmpty()) {
                break;
            }
            for (JsonNode item : items) {
                votes.add(parseVote(item));
            }
            if (items.size() < PAGE_SIZE) {
                break; // last page
            }
            skip += PAGE_SIZE;
        }
        return votes.size() > maxVotes ? votes.subList(0, maxVotes) : votes;
    }

    static MemberVote parseVote(JsonNode item) {
        JsonNode division = item.path("PublishedDivision");
        return new MemberVote(
                item.path("MemberId").asLong(),
                division.path("DivisionId").asLong(),
                parseDate(division.path("Date").asText("")),
                division.path("Title").asText(""),
                outcomeOf(item));
    }

    static String outcomeOf(JsonNode item) {
        if (item.path("MemberVotedAye").asBoolean(false)) return OUTCOME_AYE;
        if (item.path("MemberVotedNo").asBoolean(false)) return OUTCOME_NO;
        return OUTCOME_ABSENT;
    }

    /** API dates look like {@code 2026-12-14T19:41:00} (no zone); null when unparseable. */
    static LocalDate parseDate(String text) {
        if (text == null || text.length() < 10) return null;
        try {
            return LocalDate.parse(text.substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }
}
