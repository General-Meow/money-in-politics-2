import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  getInfluenceScore,
  PoliticianInfluenceScore,
} from '../services/api';
import '../influence.css';

/** Concentration above this triggers the small-donor-pool alert badge (FR-13). */
const HIGH_CONCENTRATION = 80;

function band(score: number): 'high' | 'medium' | 'low' {
  if (score >= 80) return 'high';
  if (score >= 50) return 'medium';
  return 'low';
}

/** Plain-language explanation of the two sub-scores (FR-13 detail widget). */
function explain(score: PoliticianInfluenceScore): string {
  const concentration = score.donorConcentrationScore ?? 0;
  const diversity = score.connectionDiversityScore ?? 0;
  const concentrationPhrase =
    concentration >= HIGH_CONCENTRATION
      ? 'concentrated donor support'
      : concentration <= 30
        ? 'well-spread donor support'
        : 'moderate donor concentration';
  const diversityPhrase =
    diversity >= 80
      ? 'diverse connections'
      : diversity <= 30
        ? 'a narrow network of connections'
        : 'a mix of connection types';
  return `High influence from ${concentrationPhrase} and ${diversityPhrase}.`;
}

function Gauge({ label, score }: { label: string; score: number }) {
  return (
    <div className="influence-gauge">
      <div className="influence-gauge-label">
        <span>{label}</span>
        <span className="influence-gauge-value">{score}/100</span>
      </div>
      <div
        className="influence-gauge-track"
        role="meter"
        aria-label={label}
        aria-valuenow={score}
        aria-valuemin={0}
        aria-valuemax={100}
      >
        <div className={`influence-gauge-fill gauge-${band(score)}`} style={{ width: `${score}%` }} />
      </div>
    </div>
  );
}

/**
 * Story 3.3 (FR-13): influence score widget for the politician detail page —
 * combined score, both sub-score gauges, plain-language explanation, a
 * "See Breakdown" expandable panel (top-donor shares + relationship-type
 * counts), the >80 concentration alert badge, and an insufficient-data
 * state. On mobile it renders as a compact card with stacked gauges (UX-DR4).
 */
export function InfluenceScoreWidget({ politicianId }: { politicianId: string }) {
  const [score, setScore] = useState<PoliticianInfluenceScore | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [breakdownOpen, setBreakdownOpen] = useState(false);
  // Sequence guard: only the most recent request may publish results.
  const latestRequest = useRef(0);

  const load = useCallback(async () => {
    const requestId = ++latestRequest.current;
    setLoading(true);
    setError(null);
    try {
      const result = await getInfluenceScore(politicianId);
      if (requestId === latestRequest.current) {
        setScore(result);
      }
    } catch {
      if (requestId === latestRequest.current) {
        setError('Could not load the influence score. Please try again.');
      }
    } finally {
      if (requestId === latestRequest.current) {
        setLoading(false);
      }
    }
  }, [politicianId]);

  useEffect(() => {
    load();
    return () => {
      latestRequest.current += 1;
    };
  }, [load]);

  return (
    <section className="influence-widget" aria-label="Influence score">
      <div className="influence-widget-header">
        <h2>Influence score</h2>
        <Link to="/influence" className="influence-rankings-link">Show Influence Rankings</Link>
      </div>

      {loading && <p className="status-message" role="status">Loading influence score…</p>}
      {error && <p className="status-message error" role="alert">{error}</p>}

      {score && !loading && !error && (
        score.insufficientData ? (
          <p className="influence-insufficient" role="note">
            Not enough data to score this politician yet — there are no
            recorded donations or connections to measure.
          </p>
        ) : (
          <>
            <div className="influence-main">
              <p className="influence-combined" aria-label="Combined influence score">
                {score.combinedInfluenceScore}
                <span className="influence-combined-scale">/100</span>
              </p>
              {score.donorConcentrationScore != null &&
                score.donorConcentrationScore > HIGH_CONCENTRATION && (
                  <p
                    className="influence-alert"
                    title="This may indicate closer relationships with specific interests"
                  >
                    <span className="influence-alert-badge" aria-hidden="true">⚠</span>
                    Note: this politician receives most funding from a small
                    donor pool.
                  </p>
                )}
            </div>

            <div className="influence-gauges">
              {score.donorConcentrationScore != null && (
                <Gauge label="Donor concentration" score={score.donorConcentrationScore} />
              )}
              {score.connectionDiversityScore != null && (
                <Gauge label="Connection diversity" score={score.connectionDiversityScore} />
              )}
            </div>

            <p className="influence-explanation">{explain(score)}</p>

            <button
              type="button"
              className="influence-breakdown-toggle"
              aria-expanded={breakdownOpen}
              onClick={() => setBreakdownOpen((open) => !open)}
            >
              {breakdownOpen ? 'Hide Breakdown' : 'See Breakdown'}
            </button>

            {breakdownOpen && (
              <div className="influence-breakdown">
                <h3>Where the score comes from</h3>

                <h4>Top donors — share of total funding</h4>
                {score.topDonors && score.topDonors.length > 0 ? (
                  <ul className="influence-donor-chart">
                    {score.topDonors.map((donor) => (
                      <li key={donor.donorId}>
                        <span className="influence-donor-name">{donor.donorName}</span>
                        <span className="influence-donor-bar-track">
                          <span
                            className="influence-donor-bar"
                            style={{ width: `${Math.min(100, donor.percentage)}%` }}
                          />
                        </span>
                        <span className="influence-donor-pct">{donor.percentage}%</span>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <p className="empty-note">No donor breakdown available.</p>
                )}

                <h4>Connections by type</h4>
                {score.relationshipTypeCounts && score.relationshipTypeCounts.length > 0 ? (
                  <ul className="influence-rel-counts">
                    {score.relationshipTypeCounts.map((rel) => (
                      <li key={rel.relationshipType}>
                        <span className="influence-rel-type">{rel.relationshipType}</span>
                        <span className="influence-rel-count">{rel.count}</span>
                      </li>
                    ))}
                  </ul>
                ) : (
                  <p className="empty-note">No connection breakdown available.</p>
                )}

                <p className="influence-interpretation">
                  Donor concentration scores how much of this politician's
                  funding comes from their top five donors (higher = fewer,
                  larger donors). Connection diversity scores how many
                  different kinds of relationships and entity types they are
                  connected to (higher = broader network). The combined score
                  is the average of the two.
                </p>
              </div>
            )}
          </>
        )
      )}
    </section>
  );
}
