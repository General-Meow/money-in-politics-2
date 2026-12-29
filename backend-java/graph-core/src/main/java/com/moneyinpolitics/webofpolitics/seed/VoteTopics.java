package com.moneyinpolitics.webofpolitics.seed;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Issue/topic classifier for Commons division titles (Story 3.1, FR-9).
 *
 * <p>The Commons Votes API publishes no topic categories, so divisions are
 * mapped to the seven source topics by ordered keyword rules (first match
 * wins); anything unmatched falls under {@link #OTHER}. Rules are ordered so
 * specific topics (Justice, Health) win before broader ones (Taxation), and
 * "Highways (Financing)" lands in Transport because "financing" does not
 * contain "finance". Short, collision-prone keywords ("tax", "bus", "road")
 * are matched with surrounding spaces against a space-padded title, so
 * "private" never matches "vat" and "business" never matches "bus".
 */
public final class VoteTopics {

    public static final List<String> TOPICS = List.of(
            "Taxation & Finance",
            "Environment & Climate Change",
            "Education & Skills",
            "Health & Social Care",
            "Housing & Planning",
            "Transport & Infrastructure",
            "Justice & Home Affairs");

    public static final String OTHER = "Other";

    private static final List<Map.Entry<String, String[]>> RULES = List.of(
            Map.entry("Justice & Home Affairs", new String[]{
                    "immigration", "asylum", "justice", "home affairs", "police", "policing",
                    "crime", "court", "sentencing", "prison", "probation", "terrorism", "border"}),
            Map.entry("Health & Social Care", new String[]{
                    "health", "nhs", "maternity", "social care", "mental health", "welfare",
                    "hospital", "medic", "cancer", "care quality"}),
            Map.entry("Education & Skills", new String[]{
                    "education", "school", "universit", "student", "skill", "apprentic",
                    "teach", "academy"}),
            Map.entry("Housing & Planning", new String[]{
                    "housing", "tenancy", "rented", "landlord", "tenant", "planning",
                    "leasehold", "home ownership"}),
            Map.entry("Transport & Infrastructure", new String[]{
                    "transport", "rail", "railway", "highway", " bus ", "roads", " road ",
                    "aviation", "infrastructure", "cycling", "freight", "shipping"}),
            Map.entry("Environment & Climate Change", new String[]{
                    "climate", "environment", "net zero", "emission", "ecolog",
                    "renewable", "biodiversity", "wildlife"}),
            Map.entry("Taxation & Finance", new String[]{
                    " tax ", "taxation", "levy", "finance", "budget", "stamp duty",
                    "national insurance", "customs", "revenue", "borrowing"}));

    private VoteTopics() {}

    /** Classify a division title into one of the seven source topics, or Other. */
    public static String classify(String title) {
        String t = " " + (title == null ? "" : title).toLowerCase(Locale.ROOT) + " ";
        for (Map.Entry<String, String[]> rule : RULES) {
            for (String keyword : rule.getValue()) {
                if (t.contains(keyword)) {
                    return rule.getKey();
                }
            }
        }
        return OTHER;
    }
}
