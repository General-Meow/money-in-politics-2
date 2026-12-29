import React, { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  getVotingComparison,
  searchPoliticians,
  PoliticianSummary,
  VotingComparisonResponse,
} from '../services/api';
import '../compare.css';

const MAX_COMPARE = 5;

const OUTCOME_ICON: Record<string, string> = { AYE: '✓', NO: '✗', ABSENT: '⊘' };
const OUTCOME_LABEL: Record<string, string> = { AYE: 'Yes', NO: 'No', ABSENT: 'Absent' };

const dateFormatter = new Intl.DateTimeFormat('en-GB', {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
});

function formatDate(value: string | null | undefined): string {
  if (!value) {
    return '—';
  }
  const parsed = new Date(value);
  return Number.isNaN(parsed.getTime()) ? value : dateFormatter.format(parsed);
}

/** Small matchMedia hook for the mobile accordion layout (UX-DR4). */
function useIsMobile(): boolean {
  const [isMobile, setIsMobile] = useState(
    () => window.matchMedia('(max-width: 768px)').matches
  );
  useEffect(() => {
    const query = window.matchMedia('(max-width: 768px)');
    const onChange = (event: MediaQueryListEvent) => setIsMobile(event.matches);
    query.addEventListener('change', onChange);
    return () => query.removeEventListener('change', onChange);
  }, []);
  return isMobile;
}

function OutcomeCell({ outcome }: { outcome: string | undefined }) {
  if (!outcome) {
    return <span className="compare-outcome compare-none" title="No vote recorded">—</span>;
  }
  return (
    <span
      className={`compare-outcome compare-${outcome.toLowerCase()}`}
      title={OUTCOME_LABEL[outcome] ?? outcome}
    >
      {OUTCOME_ICON[outcome] ?? outcome}
    </span>
  );
}

/**
 * Story 3.2 (FR-21): compare up to five politicians side by side on the
 * analysed issues — outcomes per division with divergence highlighting,
 * Voting Bloc and outlier flags, topic filter, and the fewer-than-two
 * selection prompt. Mobile renders a vertical accordion (UX-DR4).
 */
export function ComparePoliticiansPage() {
  const isMobile = useIsMobile();
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<PoliticianSummary[] | null>(null);
  const [searching, setSearching] = useState(false);
  const [selected, setSelected] = useState<PoliticianSummary[]>([]);
  const [comparison, setComparison] = useState<VotingComparisonResponse | null>(null);
  const [topic, setTopic] = useState<string | null>(null);
  // Topic options accumulate across responses so a filtered response does not
  // shrink the dropdown to its own single topic.
  const [topicOptions, setTopicOptions] = useState<string[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSearch = useCallback(async (event: React.FormEvent) => {
    event.preventDefault();
    if (!query.trim()) {
      return;
    }
    setSearching(true);
    try {
      setResults(await searchPoliticians(query.trim()));
    } catch {
      setResults([]);
    } finally {
      setSearching(false);
    }
  }, [query]);

  const toggleSelected = (politician: PoliticianSummary) => {
    setSelected((current) => {
      const exists = current.some((p) => p.id === politician.id);
      if (exists) {
        return current.filter((p) => p.id !== politician.id);
      }
      if (current.length >= MAX_COMPARE) {
        return current;
      }
      return [...current, politician];
    });
  };

  // Fetch whenever the selection (or topic) changes with 2+ selected.
  useEffect(() => {
    if (selected.length < 2) {
      setComparison(null);
      return;
    }
    let cancelled = false;
    setLoading(true);
    setError(null);
    getVotingComparison(selected.map((p) => p.id), topic)
      .then((data) => {
        if (!cancelled) {
          setComparison(data);
          setTopicOptions((current) => {
            const merged = new Set(current);
            data.rows.forEach((row) => {
              if (row.topic) {
                merged.add(row.topic);
              }
            });
            return [...merged].sort();
          });
        }
      })
      .catch(() => {
        if (!cancelled) {
          setError('Could not load the comparison. Please try again.');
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
  }, [selected, topic]);

  // Topic filter options come from the responses (accumulated).
  const topics = topicOptions;

  const blocNames = (comparison?.blocs ?? []).map(
    (bloc) => `${bloc.politicianNameA} ↔ ${bloc.politicianNameB} (${bloc.identicalPercentage}% identical votes)`
  );

  return (
    <div className="compare-page">
      <Link to="/" className="back-link">← Back to search</Link>
      <header className="compare-header">
        <h1>Compare Voting Patterns</h1>
        <p className="compare-subtitle">
          Select 2–5 politicians to see their division votes side by side, with
          divergent votes highlighted and voting-bloc / outlier flags.
        </p>
      </header>

      <form className="compare-search" role="search" onSubmit={handleSearch}>
        <label htmlFor="compare-search-input" className="visually-hidden">
          Search politicians to compare
        </label>
        <input
          id="compare-search-input"
          type="search"
          placeholder="Search by name, constituency or party"
          value={query}
          onChange={(event) => setQuery(event.target.value)}
        />
        <button type="submit" disabled={searching}>
          {searching ? 'Searching…' : 'Search'}
        </button>
      </form>

      {results && (
        <ul className="compare-results" aria-label="Search results">
          {results.length === 0 && <li className="empty-note">No politicians found.</li>}
          {results.map((politician) => {
            const isSelected = selected.some((p) => p.id === politician.id);
            const atLimit = !isSelected && selected.length >= MAX_COMPARE;
            return (
              <li key={politician.id}>
                <button
                  type="button"
                  className={`compare-result${isSelected ? ' selected' : ''}`}
                  aria-pressed={isSelected}
                  disabled={atLimit}
                  onClick={() => toggleSelected(politician)}
                >
                  <span className="compare-result-name">{politician.name}</span>
                  {politician.party && <span className="entity-badge">{politician.party}</span>}
                  <span className="compare-result-constituency">{politician.constituency}</span>
                </button>
              </li>
            );
          })}
        </ul>
      )}

      <div className="compare-selection" aria-label="Selected politicians">
        {selected.length === 0 && (
          <p className="empty-note">Search and select politicians to compare.</p>
        )}
        {selected.map((politician) => (
          <span key={politician.id} className="compare-chip">
            {politician.name}
            <button
              type="button"
              aria-label={`Remove ${politician.name}`}
              onClick={() => toggleSelected(politician)}
            >
              ×
            </button>
          </span>
        ))}
        {selected.length > 0 && selected.length < 2 && (
          <p className="compare-prompt" role="status">
            Select at least {2 - selected.length} more politician{2 - selected.length === 1 ? '' : 's'} to
            compare.
          </p>
        )}
        {selected.length >= 2 && (
          <div className="compare-topic-filter">
            <label htmlFor="compare-topic">Issue</label>
            <select
              id="compare-topic"
              value={topic ?? ''}
              onChange={(event) => setTopic(event.target.value || null)}
            >
              <option value="">All issues</option>
              {topics.map((name) => (
                <option key={name} value={name}>{name}</option>
              ))}
            </select>
          </div>
        )}
      </div>

      {loading && <p className="status-message" role="status">Loading comparison…</p>}
      {error && <p className="status-message error" role="alert">{error}</p>}

      {comparison && !loading && !error && (
        <>
          {blocNames.length > 0 && (
            <p className="compare-bloc-flag" role="note">
              🚩 Voting Bloc: {blocNames.join('; ')}.
            </p>
          )}
          {(comparison.outliers ?? []).map((outlier) => (
            <p key={outlier.politicianId} className="compare-outlier-flag" role="note">
              ⚠ {outlier.politicianName} voted differently from peers on{' '}
              {outlier.differingPercentage}% of issues.
            </p>
          ))}

          {comparison.rows.length === 0 ? (
            <p className="empty-note">No shared division votes for the selected issue.</p>
          ) : isMobile ? (
            /* UX-DR4: vertical accordion — one section per politician. */
            <div className="compare-accordion">
              {comparison.politicians.map((politician) => (
                <details key={politician.id} className="compare-accordion-section">
                  <summary>
                    {politician.name}
                    {politician.party && <span className="compare-result-party"> ({politician.party})</span>}
                  </summary>
                  <ul className="compare-accordion-votes">
                    {comparison.rows.map((row) => (
                      <li key={`${politician.id}-${row.divisionId}`} className={row.divergent ? 'divergent' : ''}>
                        <span className="compare-accordion-division">
                          {row.title} <span className="compare-accordion-date">{formatDate(row.voteDate)}</span>
                        </span>
                        <OutcomeCell outcome={row.outcomes[politician.id]} />
                      </li>
                    ))}
                  </ul>
                </details>
              ))}
            </div>
          ) : (
            <div className="compare-matrix-scroll">
              <table className="compare-matrix">
                <thead>
                  <tr>
                    <th scope="col">Division</th>
                    {comparison.politicians.map((politician) => (
                      <th key={politician.id} scope="col">
                        <Link to={`/politician/${encodeURIComponent(politician.id)}`} className="compare-col-link">
                          {politician.name}
                        </Link>
                        {politician.party && <span className="compare-col-party">{politician.party}</span>}
                      </th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {comparison.rows.map((row) => (
                    <tr key={row.divisionId} className={row.divergent ? 'compare-row-divergent' : ''}>
                      <td>
                        <span className="compare-division-title">{row.title}</span>
                        <span className="compare-division-meta">
                          {row.topic && <span className="compare-division-topic">{row.topic}</span>}
                          {' · '}
                          {formatDate(row.voteDate)}
                        </span>
                      </td>
                      {comparison.politicians.map((politician) => (
                        <td key={politician.id} className="compare-outcome-cell">
                          <OutcomeCell outcome={row.outcomes[politician.id]} />
                        </td>
                      ))}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <p className="source-note">
            Outcomes seeded from the Commons Votes API (Open Parliament Licence). ✓ Yes · ✗ No · ⊘
            Absent · — no seeded vote for that division. Highlighted rows show divergent votes.
          </p>
        </>
      )}
    </div>
  );
}
