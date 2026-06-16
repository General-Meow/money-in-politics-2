package com.moneyinpolitics.webofpolitics.model;

/**
 * Enumeration of entity types in the political network graph (FR1-23)
 */
public enum EntityType {
    POLITICIAN("Politician", "uk.gov.politician"),
    COMPANY("Company", "co.uk.companies"),
    DONOR("Donor", "org.moneyinpolitics.donor"),
    POLITICAL_PARTY("Political Party", "org.uk.party"),
    LOBBYING_FIRM("Lobbying Firm", "org.lobbyfirm"),
    INDIVIDUAL("Individual", "uk.gov.individual"),
    THOUGHT_TANK("Think Tank", "org.thoughttank");

    private final String displayName;
    private final String canonicalIdPattern;

    EntityType(String displayName, String canonicalIdPattern) {
        this.displayName = displayName;
        this.canonicalIdPattern = canonicalIdPattern;
    }

    public String getDisplayName() { return displayName; }
    public String getCanonicalIdPattern() { return canonicalIdPattern; }
}
