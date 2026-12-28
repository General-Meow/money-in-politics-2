package com.moneyinpolitics.webofpolitics.seed;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Component;

/**
 * Client for the parliament.uk Members API (Open Parliament Licence).
 *
 * <p>Resolves member names to current member records: id, display name,
 * party, constituency and house. Endpoint verified live 2026-12-28:
 * the search parameter is {@code name} (not {@code searchText}, which the
 * API silently ignores).
 */
@Component
public class ParliamentMembersClient {

    /** parliament.uk house ids. */
    public static final int HOUSE_COMMONS = 1;
    public static final int HOUSE_LORDS = 2;

    private final SeedProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient http;

    public ParliamentMembersClient(SeedProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.getHttpTimeoutSeconds()))
                .build();
    }

    /** A member record resolved from the Members API. */
    public record MemberRecord(
            long memberId,
            String name,
            String party,
            String constituency,
            int house,
            boolean active) {

        public String role() {
            if (house == HOUSE_COMMONS) return "Member of Parliament";
            if (house == HOUSE_LORDS) return "Member of the House of Lords";
            return "Member";
        }

        public String jurisdiction() {
            if (house == HOUSE_COMMONS) return "Westminster";
            if (house == HOUSE_LORDS) return "House of Lords";
            return "UK Parliament";
        }
    }

    /**
     * Search the Members API by name and return the best match.
     *
     * @param name politician name as typed by a user or configured for seeding
     * @return the best match (exact display-name match preferred, active members first),
     *         or {@code null} when nothing matches
     */
    public MemberRecord searchBestMatch(String name) throws Exception {
        String url = properties.getMembersApiUrl()
                + "?name=" + URLEncoder.encode(name, StandardCharsets.UTF_8)
                + "&skip=0&take=10";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(properties.getHttpTimeoutSeconds()))
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Members API returned HTTP " + response.statusCode() + " for '" + name + "'");
        }
        JsonNode items = objectMapper.readTree(response.body()).path("items");
        List<MemberRecord> candidates = new ArrayList<>();
        for (JsonNode item : items) {
            JsonNode value = item.path("value");
            JsonNode membership = value.path("latestHouseMembership");
            JsonNode party = value.path("latestParty");
            candidates.add(new MemberRecord(
                    value.path("id").asLong(),
                    value.path("nameDisplayAs").asText(""),
                    party.path("name").asText(""),
                    membership.path("membershipFrom").asText(""),
                    membership.path("house").asInt(0),
                    membership.path("membershipStatus").path("statusIsActive").asBoolean(false)));
        }
        return pickBest(candidates, name);
    }

    /**
     * Pick the best match: prefer exact display-name equality (case-insensitive),
     * then active membership, then first returned.
     */
    static MemberRecord pickBest(List<MemberRecord> candidates, String query) {
        if (candidates.isEmpty()) return null;
        String q = query.trim().toLowerCase();
        MemberRecord exactActive = null;
        MemberRecord exact = null;
        for (MemberRecord c : candidates) {
            if (c.name().toLowerCase().equals(q)) {
                if (c.active()) {
                    if (exactActive == null) exactActive = c;
                } else if (exact == null) {
                    exact = c;
                }
            }
        }
        if (exactActive != null) return exactActive;
        if (exact != null) return exact;
        return candidates.get(0);
    }
}