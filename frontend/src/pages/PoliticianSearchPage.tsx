import React, { useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { searchPoliticians, PoliticianSummary } from '../services/api';
import './politician.css';

/**
 * FR-1: search real UK politicians by name or constituency and pick a
 * result from a list. Every result shows party and constituency/jurisdiction
 * so same-name politicians are disambiguated (AC1).
 */
export function PoliticianSearchPage() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<PoliticianSummary[] | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  // Sequence guard: only the most recent request may publish results, so a
  // slow earlier response can never overwrite a newer search's list.
  const latestRequest = useRef(0);

  const runSearch = async (rawQuery: string) => {
    const trimmed = rawQuery.trim();
    if (!trimmed) {
      return;
    }
    const requestId = ++latestRequest.current;
    setLoading(true);
    setError(null);
    try {
      const data = await searchPoliticians(trimmed);
      if (requestId === latestRequest.current) {
        setResults(data);
      }
    } catch (err) {
      console.error('Search failed:', err);
      if (requestId === latestRequest.current) {
        setResults(null);
        setError('Search failed. Please try again.');
      }
    } finally {
      if (requestId === latestRequest.current) {
        setLoading(false);
      }
    }
  };

  const handleSearch = (e: React.FormEvent) => {
    e.preventDefault();
    runSearch(query);
  };

  const popularSearches = [
    { name: 'Wes Streeting' },
    { name: 'Angela Rayner' },
    { name: 'Yvette Cooper' },
  ];

  return (
    <div className="search-page">
      <header className="search-header">
        <h1>Find your MP</h1>
        <p className="search-subtitle">
          Search by name or constituency. Donation data comes from the
          Electoral Commission's regulated donations register.
        </p>
        <p className="search-subtitle">
          Journalists and researchers:{' '}
          <Link to="/graph/explore">explore the network graph</Link>,{' '}
          <Link to="/influence">see the influence rankings</Link>, or{' '}
          <Link to="/compare">compare voting patterns</Link>.
        </p>
      </header>

      <form onSubmit={handleSearch} className="search-form" role="search">
        <label htmlFor="politician-search" className="visually-hidden">
          Search politicians by name or constituency
        </label>
        <input
          id="politician-search"
          type="search"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          placeholder="e.g. Streeting or Ilford North"
          autoComplete="off"
          enterKeyHint="search"
        />
        <button type="submit" disabled={loading || !query.trim()}>
          {loading ? 'Searching…' : 'Search'}
        </button>
      </form>

      <div className="popular-searches">
        <span className="popular-label">Popular:</span>
        {popularSearches.map((p) => (
          <button
            key={p.name}
            type="button"
            className="popular-chip"
            disabled={loading}
            onClick={() => {
              setQuery(p.name);
              runSearch(p.name);
            }}
          >
            {p.name}
          </button>
        ))}
      </div>

      <section className="search-results" aria-live="polite" aria-busy={loading}>
        {loading && <p className="status-message">Searching…</p>}

        {!loading && error && <p className="status-message error">{error}</p>}

        {!loading && !error && results === null && (
          <div className="empty-state">
            <p>Search for a politician by name or constituency to get started.</p>
          </div>
        )}

        {!loading && !error && results !== null && results.length === 0 && (
          <div className="empty-state" role="status">
            <p className="empty-title">No politicians found.</p>
            <p>
              Try a different spelling, part of a name, or a constituency name
              (for example &ldquo;Ilford North&rdquo;). Only MPs and peers
              covered by the parliament.uk members data are included.
            </p>
          </div>
        )}

        {!loading && !error && results !== null && results.length > 0 && (
          <>
            <p className="results-count">
              {results.length} {results.length === 1 ? 'politician' : 'politicians'} found
            </p>
            <ul className="result-list">
              {results.map((politician) => (
                <li key={politician.id}>
                  {/* Single-destination card: one link wraps the whole result. */}
                  <Link
                    className="result-card"
                    to={`/politician/${encodeURIComponent(politician.id)}`}
                  >
                    <article>
                      <h2 className="result-name">{politician.name}</h2>
                      <p className="result-meta">
                        <span className="result-role">{politician.role}</span>
                        {politician.party && (
                          <span className="result-party">{politician.party}</span>
                        )}
                      </p>
                      <p className="result-constituency">
                        {politician.constituency}
                        {politician.jurisdiction && (
                          <span className="result-jurisdiction"> ({politician.jurisdiction})</span>
                        )}
                      </p>
                    </article>
                  </Link>
                </li>
              ))}
            </ul>
          </>
        )}
      </section>
    </div>
  );
}
