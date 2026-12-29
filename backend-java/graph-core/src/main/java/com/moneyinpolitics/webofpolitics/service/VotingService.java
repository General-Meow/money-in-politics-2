package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;

/**
 * Voting analysis service (Story 3.1, FR-9). Donor alignment and influence
 * scores (Stories 3.2/3.3) join this service when those stories are built.
 */
public interface VotingService {

    /**
     * A politician's seeded division votes, newest first, with the distinct
     * topic categories for the filter and the seed fetch date for provenance.
     *
     * @throws org.springframework.web.server.ResponseStatusException 404 when the politician is unknown
     */
    VotingRecordResponse getVotingRecord(String politicianId);
}
