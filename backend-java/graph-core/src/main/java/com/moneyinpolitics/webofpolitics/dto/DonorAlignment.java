package com.moneyinpolitics.webofpolitics.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO: donor alignment analysis for one politician (FR-10, Story 3.2).
 *
 * <p>The alignment percentage is a <strong>proxy</strong>: public data records no donor positions
 * on divisions, so a donor's position on a division is the strict-majority outcome (more Ayes than
 * Noes among those who voted) of that donor's attributed party's <em>other</em> seeded MPs in that
 * division. A division yields no recorded position for the party when no other seeded MP of the
 * party voted or when their votes tie. Donors whose party attribution cannot be resolved are
 * excluded from the percentage and listed with {@code noRecordedPosition}.
 */
public class DonorAlignment {

  private String politicianId;
  private String politicianName;

  /** False when the politician has no voting data — nothing to align. */
  private boolean computable;

  /** Null when not computable or no donor has a recorded position. */
  private Integer overallAlignmentPercentage;

  /** Divisions where at least one analysed donor had a recorded position. */
  private int divisionsAnalysed;

  /** Remaining divisions of the politician's record, with the reason. */
  private int divisionsExcluded;

  private String exclusionReason;

  /** Period covered by the analysed divisions. */
  private LocalDate periodStart;

  private LocalDate periodEnd;

  /** How many of the analysed donors have no recorded position (summary). */
  private int donorsWithoutRecordedPosition;

  /** Donors with positions first (alignment desc), no-position donors last. */
  private List<DonorRow> donors;

  /** Alignment per topic — drives the 80%+ topic banners. */
  private List<TopicRow> topics;

  public String getPoliticianId() {
    return politicianId;
  }

  public void setPoliticianId(String politicianId) {
    this.politicianId = politicianId;
  }

  public String getPoliticianName() {
    return politicianName;
  }

  public void setPoliticianName(String politicianName) {
    this.politicianName = politicianName;
  }

  public boolean isComputable() {
    return computable;
  }

  public void setComputable(boolean computable) {
    this.computable = computable;
  }

  public Integer getOverallAlignmentPercentage() {
    return overallAlignmentPercentage;
  }

  public void setOverallAlignmentPercentage(Integer overallAlignmentPercentage) {
    this.overallAlignmentPercentage = overallAlignmentPercentage;
  }

  public int getDivisionsAnalysed() {
    return divisionsAnalysed;
  }

  public void setDivisionsAnalysed(int divisionsAnalysed) {
    this.divisionsAnalysed = divisionsAnalysed;
  }

  public int getDivisionsExcluded() {
    return divisionsExcluded;
  }

  public void setDivisionsExcluded(int divisionsExcluded) {
    this.divisionsExcluded = divisionsExcluded;
  }

  public String getExclusionReason() {
    return exclusionReason;
  }

  public void setExclusionReason(String exclusionReason) {
    this.exclusionReason = exclusionReason;
  }

  public LocalDate getPeriodStart() {
    return periodStart;
  }

  public void setPeriodStart(LocalDate periodStart) {
    this.periodStart = periodStart;
  }

  public LocalDate getPeriodEnd() {
    return periodEnd;
  }

  public void setPeriodEnd(LocalDate periodEnd) {
    this.periodEnd = periodEnd;
  }

  public int getDonorsWithoutRecordedPosition() {
    return donorsWithoutRecordedPosition;
  }

  public void setDonorsWithoutRecordedPosition(int donorsWithoutRecordedPosition) {
    this.donorsWithoutRecordedPosition = donorsWithoutRecordedPosition;
  }

  public List<DonorRow> getDonors() {
    return donors;
  }

  public void setDonors(List<DonorRow> donors) {
    this.donors = donors;
  }

  public List<TopicRow> getTopics() {
    return topics;
  }

  public void setTopics(List<TopicRow> topics) {
    this.topics = topics;
  }

  /** One analysed donor: alignment against their attributed party's positions. */
  public static class DonorRow {
    private String donorId;
    private String donorName;

    /** Attributed party name, null when attribution could not be resolved. */
    private String partyName;

    private BigDecimal totalAmount;

    /** True when no recorded position exists (unattributed, or no shared vote). */
    private boolean noRecordedPosition;

    /** Null when noRecordedPosition. */
    private Integer alignmentPercentage;

    private int sharedVotes;
    private int matchedVotes;

    public String getDonorId() {
      return donorId;
    }

    public void setDonorId(String donorId) {
      this.donorId = donorId;
    }

    public String getDonorName() {
      return donorName;
    }

    public void setDonorName(String donorName) {
      this.donorName = donorName;
    }

    public String getPartyName() {
      return partyName;
    }

    public void setPartyName(String partyName) {
      this.partyName = partyName;
    }

    public BigDecimal getTotalAmount() {
      return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
      this.totalAmount = totalAmount;
    }

    public boolean isNoRecordedPosition() {
      return noRecordedPosition;
    }

    public void setNoRecordedPosition(boolean noRecordedPosition) {
      this.noRecordedPosition = noRecordedPosition;
    }

    public Integer getAlignmentPercentage() {
      return alignmentPercentage;
    }

    public void setAlignmentPercentage(Integer alignmentPercentage) {
      this.alignmentPercentage = alignmentPercentage;
    }

    public int getSharedVotes() {
      return sharedVotes;
    }

    public void setSharedVotes(int sharedVotes) {
      this.sharedVotes = sharedVotes;
    }

    public int getMatchedVotes() {
      return matchedVotes;
    }

    public void setMatchedVotes(int matchedVotes) {
      this.matchedVotes = matchedVotes;
    }
  }

  /** Alignment on one topic — the 80%+ banner keys off this. */
  public static class TopicRow {
    private String topic;
    private int alignmentPercentage;
    private int sharedVotes;

    public String getTopic() {
      return topic;
    }

    public void setTopic(String topic) {
      this.topic = topic;
    }

    public int getAlignmentPercentage() {
      return alignmentPercentage;
    }

    public void setAlignmentPercentage(int alignmentPercentage) {
      this.alignmentPercentage = alignmentPercentage;
    }

    public int getSharedVotes() {
      return sharedVotes;
    }

    public void setSharedVotes(int sharedVotes) {
      this.sharedVotes = sharedVotes;
    }
  }
}
