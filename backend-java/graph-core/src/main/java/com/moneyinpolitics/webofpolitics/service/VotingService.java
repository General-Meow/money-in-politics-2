package com.moneyinpolitics.webofpolitics.service;

import com.moneyinpolitics.webofpolitics.dto.DonorAlignment;
import com.moneyinpolitics.webofpolitics.dto.PoliticianInfluenceScore;
import com.moneyinpolitics.webofpolitics.dto.VotingComparison;
import com.moneyinpolitics.webofpolitics.dto.VotingRecordResponse;
import java.util.List;

/**
 * Voting analysis service (Story 3.1, FR-9; Story 3.3, FR-13). Donor alignment (Story 3.2) joins
 * this service when that story is built.
 */
public interface VotingService {

  /**
   * A politician's seeded division votes, newest first, with the distinct topic categories for the
   * filter and the seed fetch date for provenance.
   *
   * @throws org.springframework.web.server.ResponseStatusException 404 when the politician is
   *     unknown
   */
  VotingRecordResponse getVotingRecord(String politicianId);

  /**
   * Every seeded politician scored for influence (FR-13), ranked by combined score descending;
   * politicians with insufficient data rank last. Ties break on name.
   */
  List<PoliticianInfluenceScore> getInfluenceRankings();

  /**
   * One politician's influence score with breakdown (FR-13 detail widget).
   *
   * @throws org.springframework.web.server.ResponseStatusException 404 when the politician is
   *     unknown
   */
  PoliticianInfluenceScore getInfluenceScore(String politicianId);

  /**
   * Donor alignment analysis (FR-10, Story 3.2): the proxy alignment of the politician's votes
   * against the party positions of their donors, filtered to donors at or above {@code
   * minDonationAmount}.
   *
   * @throws org.springframework.web.server.ResponseStatusException 404 when the politician is
   *     unknown
   */
  DonorAlignment getDonorAlignment(String politicianId, double minDonationAmount);

  /**
   * Side-by-side voting comparison of the selected politicians (FR-21, Story 3.2), optionally
   * restricted to one topic.
   *
   * @throws org.springframework.web.server.ResponseStatusException 400 for an empty or oversized
   *     selection, 404 when any politician is unknown
   */
  VotingComparison getVotingComparison(List<String> politicianIds, String topicFilter);
}
