package com.moneyinpolitics.webofpolitics.seed;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Configuration for the real-data seed loader (Story 1.1, FR-1).
 *
 * <p>Sources are official and open (INV-2 source etiquette):
 * <ul>
 *   <li>parliament.uk Members API (Open Parliament Licence)</li>
 *   <li>Electoral Commission donations register (OGL)</li>
 * </ul>
 */
@Component
@ConfigurationProperties(prefix = "app.seed")
public class SeedProperties {

    /** Run the seed loader on startup. Idempotent: re-running does not duplicate records. */
    private boolean enabled = true;

    /** parliament.uk Members API search endpoint. */
    private String membersApiUrl = "https://members-api.parliament.uk/api/Members/Search";

    /** Electoral Commission donations register CSV export endpoint. */
    private String ecApiUrl = "https://search.electoralcommission.org.uk/api/csv/Donations";

    /** Commons Votes API member-voting endpoint (Open Parliament Licence). */
    private String votesApiUrl = "https://commonsvotes-api.parliament.uk/data/divisions.json/membervoting";

    /** Names of MPs to resolve from the Members API and seed. */
    private List<String> mpNames = List.of(
            "Wes Streeting",
            "Angela Rayner",
            "Yvette Cooper",
            "Keir Starmer",
            "Mike Reader",
            "Miatta Fahnbulleh",
            "Stephen Flynn");

    /** Names of political parties (as registered with the Electoral Commission) to seed. */
    private List<String> partyNames = List.of(
            "Labour Party",
            "Scottish National Party (SNP)",
            "Liberal Democrats");

    /** Maximum registered donations loaded per recipient (MP or party). */
    private int donationsPerRecipient = 60;

    /** Maximum division votes loaded per MP (the API pages at 25; deeper history is paginated). */
    private int maxVotesPerMp = 100;

    /** HTTP timeout for source fetches, in seconds. */
    private int httpTimeoutSeconds = 45;

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getMembersApiUrl() { return membersApiUrl; }
    public void setMembersApiUrl(String membersApiUrl) { this.membersApiUrl = membersApiUrl; }
    public String getEcApiUrl() { return ecApiUrl; }
    public void setEcApiUrl(String ecApiUrl) { this.ecApiUrl = ecApiUrl; }
    public List<String> getMpNames() { return mpNames; }
    public void setMpNames(List<String> mpNames) { this.mpNames = mpNames; }
    public List<String> getPartyNames() { return partyNames; }
    public void setPartyNames(List<String> partyNames) { this.partyNames = partyNames; }
    public int getDonationsPerRecipient() { return donationsPerRecipient; }
    public void setDonationsPerRecipient(int donationsPerRecipient) { this.donationsPerRecipient = donationsPerRecipient; }
    public String getVotesApiUrl() { return votesApiUrl; }
    public void setVotesApiUrl(String votesApiUrl) { this.votesApiUrl = votesApiUrl; }
    public int getMaxVotesPerMp() { return maxVotesPerMp; }
    public void setMaxVotesPerMp(int maxVotesPerMp) { this.maxVotesPerMp = maxVotesPerMp; }
    public int getHttpTimeoutSeconds() { return httpTimeoutSeconds; }
    public void setHttpTimeoutSeconds(int httpTimeoutSeconds) { this.httpTimeoutSeconds = httpTimeoutSeconds; }
}