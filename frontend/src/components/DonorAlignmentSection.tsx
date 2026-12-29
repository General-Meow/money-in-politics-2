import React, { useCallback, useEffect, useRef, useState } from 'react';
import {
  getDonorAlignment,
  DonorAlignmentResponse,
} from '../services/api';
import '../alignment.css';

const THRESHOLDS: { value: number; label: string }[] = [
  { value: 0, label: 'All Donors' },
  { value: 5000, label: 'Significant (£5,000+)' },
  { value: 20000, label: 'Major (£20,000+)' },
];

const PROXY_NOTE =
  'Proxy: public data records no donor positions on divisions. A donor’s position is the majority outcome of their attributed party’s other seeded MPs in that division.';

function formatDate(value: string | null | undefined): string {
  if (!value) {
    return '—';
  }
  const parsed = new Date(value);
  return Number.isNaN(parsed.getTime())
    ? value
    : new Intl.DateTimeFormat('en-GB', { day: 'numeric', month: 'short', year: 'numeric' }).format(parsed);
}

/**
 * Story 3.2 (FR-10): donor alignment analysis on the politician detail page —
 * overall percentage with honest coverage counts, the 80%+ topic banners, the
 * donation-threshold filter, and the donor breakdown. On mobile the metrics
 * render as large tappable cards (UX-DR4).
 */
export function DonorAlignmentSection({ politicianId }: { politicianId: string }) {
  const [data, setData] = useState<DonorAlignmentResponse | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [threshold, setThreshold] = useState(0);
  const [breakdownOpen, setBreakdownOpen] = useState(false);
  // Sequence guard: only the most recent request may publish results.
  const latestRequest = useRef(0);

  const load = useCallback(
    async (minAmount: number) => {
      const requestId = ++latestRequest.current;
      setLoading(true);
      setError(null);
      try {
        const result = await getDonorAlignment(politicianId, minAmount);
        if (requestId === latestRequest.current) {
          setData(result);
        }
      } catch {
        if (requestId === latestRequest.current) {
          setError('Could not load donor alignment. Please try again.');
        }
      } finally {
        if (requestId === latestRequest.current) {
          setLoading(false);
        }
      }
    },
    [politicianId]
  );

  useEffect(() => {
    load(threshold);
    return () => {
      latestRequest.current += 1;
    };
    // Only the politician drives the initial load; threshold changes go
    // through handleThresholdChange.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [politicianId]);

  const handleThresholdChange = (value: number) => {
    setThreshold(value);
    load(value);
  };

  const highTopics = (data?.topics ?? []).filter((t) => t.alignmentPercentage >= 80);

  return (
    <section className="alignment-section" aria-label="Donor alignment analysis">
      <div className="alignment-header">
        <h2>Donor Alignment Analysis</h2>
        <div className="alignment-threshold">
          <label htmlFor={`alignment-threshold-${politicianId}`}>Filter by donation threshold</label>
          <select
            id={`alignment-threshold-${politicianId}`}
            value={threshold}
            onChange={(event) => handleThresholdChange(Number(event.target.value))}
          >
            {THRESHOLDS.map((option) => (
              <option key={option.value} value={option.value}>
                {option.label}
              </option>
            ))}
          </select>
        </div>
      </div>

      {loading && <p className="status-message" role="status">Loading donor alignment…</p>}
      {error && <p className="status-message error" role="alert">{error}</p>}

      {data && !loading && !error && !data.computable && (
        <p className="alignment-uncomputable" role="note">
          Alignment cannot be calculated — there is no voting data for this
          politician yet.
        </p>
      )}

      {data && !loading && !error && data.computable && (
        <>
          {/* UX-DR4: the overall metric is a large card on every breakpoint. */}
          <div className="alignment-metric-card">
            <p className="alignment-overall">
              {data.overallAlignmentPercentage == null ? (
                <span className="alignment-no-position">
                  No recorded donor positions in the analysed window
                </span>
              ) : (
                <>
                  <span className="alignment-overall-number">{data.overallAlignmentPercentage}%</span>
                  <span className="alignment-overall-caption">
                    of shared votes align with donors’ attributed parties
                  </span>
                </>
              )}
            </p>
            <p className="alignment-coverage">
              {data.divisionsAnalysed} of {data.divisionsAnalysed + data.divisionsExcluded} divisions
              analysed
              {data.divisionsExcluded > 0 && (
                <>, {data.divisionsExcluded} excluded</>
              )}
              {data.periodStart && data.periodEnd && (
                <> · {formatDate(data.periodStart)} – {formatDate(data.periodEnd)}</>
              )}
            </p>
            {data.divisionsExcluded > 0 && data.exclusionReason && (
              <p className="alignment-exclusion">{data.exclusionReason}</p>
            )}
          </div>

          {highTopics.length > 0 && (
            <div className="alignment-high-banner" role="note">
              <p className="alignment-high-title">⚑ High Donor Alignment (80%+)</p>
              {highTopics.map((topic) => (
                <p key={topic.topic} className="alignment-high-topic">
                  {topic.topic}: {topic.alignmentPercentage}% of shared votes align with the majority
                  positions of your donors’ attributed parties.
                </p>
              ))}
              <p className="alignment-proxy-note">{PROXY_NOTE}</p>
            </div>
          )}

          <button
            type="button"
            className="alignment-breakdown-toggle"
            aria-expanded={breakdownOpen}
            onClick={() => setBreakdownOpen((open) => !open)}
          >
            {breakdownOpen ? 'Hide Breakdown' : 'See Breakdown'}
          </button>

          {breakdownOpen && (
            <div className="alignment-breakdown">
              <p className="alignment-donor-summary">
                {data.donors.length} donor{data.donors.length === 1 ? '' : 's'} analysed
                {data.donorsWithoutRecordedPosition > 0 && (
                  <>, {data.donorsWithoutRecordedPosition} with no recorded position</>
                )}
                .
              </p>
              {data.donors.length === 0 ? (
                <p className="empty-note">
                  No donors at or above this threshold.
                </p>
              ) : (
                <ul className="alignment-donor-list">
                  {data.donors.map((donor) => (
                    <li
                      key={donor.donorId}
                      className={`alignment-donor-row${donor.noRecordedPosition ? ' no-position' : ''}`}
                    >
                      <span className="alignment-donor-name">
                        {donor.donorName}
                        {donor.partyName && (
                          <span className="alignment-donor-party"> ({donor.partyName})</span>
                        )}
                      </span>
                      {donor.noRecordedPosition ? (
                        <span className="alignment-no-position-label">no recorded position</span>
                      ) : (
                        <span className="alignment-donor-stats">
                          <span className="alignment-donor-bar-track">
                            <span
                              className="alignment-donor-bar"
                              style={{ width: `${donor.alignmentPercentage}%` }}
                            />
                          </span>
                          <span className="alignment-donor-pct">{donor.alignmentPercentage}%</span>
                          <span className="alignment-donor-shared">
                            {donor.matchedVotes}/{donor.sharedVotes} shared votes
                          </span>
                        </span>
                      )}
                    </li>
                  ))}
                </ul>
              )}
              <p className="alignment-proxy-note">{PROXY_NOTE}</p>
            </div>
          )}
        </>
      )}
    </section>
  );
}
