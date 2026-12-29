import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getInfluenceRankings, PoliticianInfluenceScore } from '../services/api';
import '../influence.css';

type Filter = 'all' | 'high' | 'medium' | 'low';

const FILTERS: { value: Filter; label: string }[] = [
  { value: 'all', label: 'Show All' },
  { value: 'high', label: 'High Influence (80+)' },
  { value: 'medium', label: 'Medium Influence (50–79)' },
  { value: 'low', label: 'Low Influence (<50)' },
];

function matchesFilter(score: PoliticianInfluenceScore, filter: Filter): boolean {
  const combined = score.combinedInfluenceScore;
  if (combined == null) {
    // Insufficient-data entries only appear under "Show All".
    return filter === 'all';
  }
  switch (filter) {
    case 'high':
      return combined >= 80;
    case 'medium':
      return combined >= 50 && combined <= 79;
    case 'low':
      return combined < 50;
    default:
      return true;
  }
}

function Band({ score }: { score: number }) {
  const band = score >= 80 ? 'high' : score >= 50 ? 'medium' : 'low';
  return <span className={`influence-band band-${band}`}>{score}/100</span>;
}

/**
 * Story 3.3 (FR-13): influence rankings leaderboard — every politician
 * ranked by combined influence score, each entry expandable to a breakdown
 * (top 5 donors with percentages, relationship-type counts), with a
 * minimum-influence filter. On mobile the table becomes stacked cards
 * (UX-DR4).
 */
export function InfluenceRankingsPage() {
  const [scores, setScores] = useState<PoliticianInfluenceScore[] | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [filter, setFilter] = useState<Filter>('all');
  const [expanded, setExpanded] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    getInfluenceRankings()
      .then((data) => {
        if (!cancelled) {
          setScores(data);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setError('Could not load the influence rankings. Please try again.');
        }
      })
      .finally(() => {
        if (!cancelled) {
          setLoading(false);
        }
      });
    return () => {
      cancelled = true;
    };
  }, []);

  const visible = (scores ?? []).filter((score) => matchesFilter(score, filter));
  // Rank numbers follow the full ranking, not the filtered view, so a
  // politician keeps their true position when the filter changes.
  const rankOf = (score: PoliticianInfluenceScore) =>
    (scores ?? []).findIndex((s) => s.id === score.id) + 1;

  return (
    <div className="rankings-page">
      <Link to="/" className="back-link">← Back to search</Link>
      <header className="rankings-header">
        <h1>Influence Rankings</h1>
        <p className="rankings-subtitle">
          Politicians ranked by a combined influence score built from donor
          concentration and connection diversity (0–100 each).
        </p>
      </header>

      <div className="rankings-filter">
        <label htmlFor="influence-filter">Minimum influence</label>
        <select
          id="influence-filter"
          value={filter}
          onChange={(event) => setFilter(event.target.value as Filter)}
        >
          {FILTERS.map((option) => (
            <option key={option.value} value={option.value}>{option.label}</option>
          ))}
        </select>
      </div>

      {loading && <p className="status-message" role="status">Loading rankings…</p>}
      {error && <p className="status-message error" role="alert">{error}</p>}

      {scores && !loading && !error && (
        visible.length === 0 ? (
          <p className="empty-note">No politicians match this filter.</p>
        ) : (
          <ol className="rankings-list" aria-label="Influence rankings">
            {visible.map((score) => {
              const isOpen = expanded === score.id;
              return (
                <li key={score.id} className="rankings-entry">
                  <button
                    type="button"
                    className="rankings-row"
                    aria-expanded={isOpen}
                    onClick={() => setExpanded(isOpen ? null : score.id)}
                  >
                    <span className="rankings-rank">#{rankOf(score)}</span>
                    <span className="rankings-name">
                      <Link
                        to={`/politician/${encodeURIComponent(score.id)}`}
                        className="rankings-link"
                        onClick={(event) => event.stopPropagation()}
                      >
                        {score.name}
                      </Link>
                      {score.party && <span className="rankings-party">{score.party}</span>}
                    </span>
                    <span className="rankings-score">
                      {score.insufficientData || score.combinedInfluenceScore == null ? (
                        <span className="influence-band band-none">Insufficient data</span>
                      ) : (
                        <Band score={score.combinedInfluenceScore} />
                      )}
                    </span>
                    <span className="rankings-caret" aria-hidden="true">{isOpen ? '▾' : '▸'}</span>
                  </button>

                  {isOpen && (
                    <div className="rankings-breakdown">
                      {score.insufficientData ? (
                        <p className="empty-note">
                          Not enough data to score this politician — no
                          recorded donations or connections.
                        </p>
                      ) : (
                        <>
                          <dl className="rankings-sub-scores">
                            <div>
                              <dt>Donor concentration</dt>
                              <dd>{score.donorConcentrationScore}/100</dd>
                            </div>
                            <div>
                              <dt>Connection diversity</dt>
                              <dd>{score.connectionDiversityScore}/100</dd>
                            </div>
                          </dl>

                          <h3>Top donors — share of total funding</h3>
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

                          <h3>Connections by type</h3>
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
                        </>
                      )}
                    </div>
                  )}
                </li>
              );
            })}
          </ol>
        )
      )}

      <p className="source-note">
        Scores are computed from seeded Electoral Commission donations and
        graph connections. Donor concentration: share of funding held by the
        top five donors. Connection diversity: distinct relationship types and
        entity categories.
      </p>
    </div>
  );
}
