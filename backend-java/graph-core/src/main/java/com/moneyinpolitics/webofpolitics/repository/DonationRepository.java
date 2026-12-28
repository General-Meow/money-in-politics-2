package com.moneyinpolitics.webofpolitics.repository;

import java.util.List;

import com.moneyinpolitics.webofpolitics.dto.DonationOverview;
import com.moneyinpolitics.webofpolitics.dto.DonationRecord;
import com.moneyinpolitics.webofpolitics.dto.TopDonor;

/**
 * Repository: donation data access for a politician's overview (FR-2).
 *
 * <p>Donations reach a politician two ways (Story 1.1 decision):
 * directly (donor → politician) or via an affiliated party
 * (donor → party ← politician AFFILIATED_WITH). Every query here must
 * cover both paths.
 */
public interface DonationRepository {

    /**
     * Aggregated overview: total received, unique donor count, date range.
     * Never null — zeros/null dates when the politician has no donations.
     */
    DonationOverview getDonationOverview(String politicianId);

    /**
     * Top donors by total amount received (direct + via affiliated parties).
     *
     * @param limit maximum number of donors to return
     */
    List<TopDonor> getTopDonorsForPolitician(String politicianId, int limit);

    /**
     * One page of the politician's full donation list, most recent first.
     *
     * @param pageNum  1-based page number
     * @param pageSize items per page
     */
    List<DonationRecord> getAllDonationsForPolitician(String politicianId, int pageNum, int pageSize);

    /** Total number of donations (direct + via affiliated parties). */
    long countAllDonationsForPolitician(String politicianId);
}