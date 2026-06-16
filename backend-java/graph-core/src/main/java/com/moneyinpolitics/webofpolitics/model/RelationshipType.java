package com.moneyinpolitics.webofpolitics.model;

/**
 * Enumeration of relationship types between entities (FR1-12)
 */
public enum RelationshipType {
    FAMILY_TIE("Family", "family"),
    DONATION("Donation", "donation"),
    BOARD_SEAT("Board Seat", "board_seat"),
    LOBBYING_CONNECTION("Lobbying", "lobbying"),
    MEDIA_APPEARANCE("Media Appearance", "media_appearance"),
    SOCIAL_CONNECTION("Social Connection", "social");

    private final String displayName;
    private final String shortCode;

    RelationshipType(String displayName, String shortCode) {
        this.displayName = displayName;
        this.shortCode = shortCode;
    }

    public String getDisplayName() { return displayName; }
    public String getShortCode() { return shortCode; }
}
