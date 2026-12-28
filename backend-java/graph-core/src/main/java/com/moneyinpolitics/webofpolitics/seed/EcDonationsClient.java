package com.moneyinpolitics.webofpolitics.seed;

import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

/**
 * Client for the Electoral Commission donations register (OGL).
 *
 * <p>Endpoint verified live 2026-12-28: the register's CSV export accepts
 * {@code query} plus filter params and returns the official register columns
 * (ECRef, RegulatedEntityName, RegulatedEntityType, Value, AcceptedDate,
 * DonorName, DonorStatus, RegulatedDoneeType, DonorId, ...).
 *
 * <p>Register semantics used by the seed (Story 1.1):
 * <ul>
 *   <li>{@code RegulatedEntityType == "Political Party"} — donation to a party</li>
 *   <li>{@code RegulatedDoneeType == "MP - Member of Parliament"} — donation
 *       directly to a specific politician</li>
 * </ul>
 */
@Component
public class EcDonationsClient {

    public static final String DONEE_TYPE_POLITICAL_PARTY = "Political Party";
    public static final String DONEE_TYPE_MP = "MP - Member of Parliament";

    private static final DateTimeFormatter EC_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SeedProperties properties;
    private final HttpClient http;

    public EcDonationsClient(SeedProperties properties) {
        this.properties = properties;
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(properties.getHttpTimeoutSeconds()))
                .build();
    }

    /** One row of the Electoral Commission donations register. */
    public record EcDonation(
            String ecRef,
            String recipientName,
            String recipientEntityType,
            String recipientType,
            BigDecimal amount,
            LocalDate acceptedDate,
            String donorName,
            String donorId,
            String donorStatus,
            String accountingUnit,
            String reportingPeriod) {
    }

    /**
     * Fetch register rows matching a free-text query, most recent first.
     *
     * <p>Verified live 2026-12-28: the endpoint ignores row-limit parameters
     * and always returns the complete result set, so {@code rows} is advisory
     * only — callers must cap how many rows they consume. Because the query
     * is sorted by AcceptedDate descending, consuming rows in order and
     * stopping early yields the most recent matching rows with a single
     * request (source etiquette, INV-2).
     *
     * @param query search text (the register matches donor and recipient names)
     * @param rows  advisory row count sent to the API (ignored server-side)
     */
    public List<EcDonation> fetch(String query, int rows) throws Exception {
        String url = properties.getEcApiUrl()
                + "?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                + "&rows=" + rows
                + "&start=0"
                + "&sort=AcceptedDate"
                + "&order=desc"
                + "&register=gb"
                + "&isIrishSourceYes=true"
                + "&isIrishSourceNo=true"
                + "&prePoll=false"
                + "&postPoll=true";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .header("Accept", "text/csv")
                .timeout(Duration.ofSeconds(properties.getHttpTimeoutSeconds()))
                .GET()
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("EC register returned HTTP " + response.statusCode() + " for query '" + query + "'");
        }
        return parseCsv(response.body());
    }

    /** Parse the register CSV (UTF-8 with BOM, quoted £-formatted amounts, dd/MM/yyyy dates). */
    static List<EcDonation> parseCsv(String csv) throws Exception {
        List<EcDonation> donations = new ArrayList<>();
        String body = csv.startsWith("\uFEFF") ? csv.substring(1) : csv;
        try (CSVParser parser = CSVParser.parse(body, CSVFormat.DEFAULT.withFirstRecordAsHeader())) {
            for (CSVRecord record : parser) {
                String ecRef = record.isMapped("ECRef") ? record.get("ECRef") : null;
                if (ecRef == null || ecRef.isBlank()) continue;
                donations.add(new EcDonation(
                        ecRef.trim(),
                        get(record, "RegulatedEntityName"),
                        get(record, "RegulatedEntityType"),
                        get(record, "RegulatedDoneeType"),
                        parseAmount(get(record, "Value")),
                        parseDate(get(record, "AcceptedDate")),
                        get(record, "DonorName"),
                        get(record, "DonorId"),
                        get(record, "DonorStatus"),
                        get(record, "AccountingUnitName"),
                        get(record, "ReportingPeriodName")));
            }
        }
        return donations;
    }

    private static String get(CSVRecord record, String name) {
        if (!record.isMapped(name)) return null;
        String v = record.get(name);
        return v == null ? null : v.trim();
    }

    /** "£16,800.00" -> 16800.00; unparsable or empty -> null. */
    static BigDecimal parseAmount(String raw) {
        if (raw == null || raw.isBlank()) return null;
        String cleaned = raw.replace("£", "").replace(",", "").replace(" ", "").trim();
        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** "01/12/2026" (dd/MM/yyyy) -> date; empty or unparsable -> null. */
    static LocalDate parseDate(String raw) {
        if (raw == null || raw.isBlank()) return null;
        try {
            return LocalDate.parse(raw.trim(), EC_DATE);
        } catch (Exception e) {
            return null;
        }
    }
}