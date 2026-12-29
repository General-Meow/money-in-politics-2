import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import {
  getPoliticianDetails,
  getPoliticianDonations,
  PoliticianDetail,
  DonationRecord,
  DonationsPage,
} from '../services/api';
import './politician.css';
import { ConnectionGraph } from '../components/ConnectionGraph';
import { VotingRecordSection } from '../components/VotingRecordSection';
import { DonorAlignmentSection } from '../components/DonorAlignmentSection';
import { InfluenceScoreWidget } from '../components/InfluenceScoreWidget';

const PAGE_SIZE = 15; // within the 10-20 items-per-page bound (AC4)

const currency = new Intl.NumberFormat('en-GB', {
  style: 'currency',
  currency: 'GBP',
  maximumFractionDigits: 2,
});

const dateFormatter = new Intl.DateTimeFormat('en-GB', {
  day: 'numeric',
  month: 'short',
  year: 'numeric',
});

function formatAmount(value: number | null | undefined): string {
  return value == null ? '—' : currency.format(value);
}

function formatDate(value: string | null | undefined): string {
  if (!value) {
    return '—';
  }
  const parsed = new Date(value);
  return Number.isNaN(parsed.getTime()) ? value : dateFormatter.format(parsed);
}

/** Map an entity type to a short badge label. */
function badgeLabel(entityType: string): string {
  switch (entityType) {
    case 'COMPANY':
      return 'Company';
    case 'INDIVIDUAL':
      return 'Individual';
    case 'POLITICAL_PARTY':
      return 'Political party';
    case 'LOBBYING_FIRM':
      return 'Lobbying firm';
    default:
      return entityType || 'Donor';
  }
}

/**
 * FR-2: politician detail page — donation summary (total, unique donors,
 * date range), top donors with entity-type badges, and a paginated
 * "view all donations" list (AC1-AC4). On mobile the summary stacks above
 * the donor list and donor entries become tappable cards (AC5/UX-DR4).
 */
export function PoliticianDetailPage() {
  const { id } = useParams<{ id: string }>();
  const [politician, setPolitician] = useState<PoliticianDetail | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const [showAll, setShowAll] = useState(false);
  const [donationsPage, setDonationsPage] = useState<DonationsPage | null>(null);
  const [donationsLoading, setDonationsLoading] = useState(false);
  const [donationsError, setDonationsError] = useState<string | null>(null);
  // Sequence guard: only the most recent donations request may publish results.
  const latestDonationsRequest = useRef(0);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    getPoliticianDetails(id!)
      .then((data) => {
        if (!cancelled) {
          setPolitician(data);
        }
      })
      .catch(() => {
        if (!cancelled) {
          setError('Could not load this politician. They may not be in the seed data yet.');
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
  }, [id]);

  const loadDonationsPage = useCallback(
    async (page: number) => {
      const requestId = ++latestDonationsRequest.current;
      setDonationsLoading(true);
      setDonationsError(null);
      try {
        const data = await getPoliticianDonations(id!, page, PAGE_SIZE);
        if (requestId === latestDonationsRequest.current) {
          setDonationsPage(data);
        }
      } catch {
        if (requestId === latestDonationsRequest.current) {
          setDonationsError('Could not load donations. Please try again.');
        }
      } finally {
        if (requestId === latestDonationsRequest.current) {
          setDonationsLoading(false);
        }
      }
    },
    [id]
  );

  const handleViewAll = () => {
    setShowAll(true);
    loadDonationsPage(1);
  };

  const handlePageChange = (page: number) => {
    loadDonationsPage(page);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  if (loading) {
    return (
      <div className="detail-page">
        <p className="status-message" role="status">Loading politician…</p>
      </div>
    );
  }

  if (error || !politician) {
    return (
      <div className="detail-page">
        <p className="status-message error" role="alert">{error ?? 'Politician not found.'}</p>
        <Link to="/" className="back-link">← Back to search</Link>
      </div>
    );
  }

  const { summary } = politician;

  return (
    <div className="detail-page">
      <Link to="/" className="back-link">← Back to search</Link>

      <header className="politician-header">
        <h1>{summary.name}</h1>
        <p className="politician-meta">
          <span className="politician-role">{summary.role}</span>
          {summary.party && <span className="politician-party">{summary.party}</span>}
        </p>
        <p className="politician-constituency">
          {summary.constituency}
          {summary.jurisdiction && (
            <span className="politician-jurisdiction"> ({summary.jurisdiction})</span>
          )}
        </p>
      </header>

      {/* Story 3.3 (FR-13): influence score widget near the top of the page —
          combined score, sub-score gauges, explanation, breakdown and the
          >80 concentration alert. Keyed by id so it refetches per politician. */}
      <InfluenceScoreWidget key={`influence-${id}`} politicianId={id!} />

      {/* FR-2 summary: total, unique donors, date range. Renders above the
          donor list on every breakpoint (source order = mobile order). */}
      <section className="donation-summary" aria-label="Donation summary">
        <h2>Donations received</h2>
        <dl className="summary-stats">
          <div className="summary-stat">
            <dt>Total received</dt>
            <dd className="summary-value">{formatAmount(politician.totalDonationsReceived)}</dd>
          </div>
          <div className="summary-stat">
            <dt>Unique donors</dt>
            <dd className="summary-value">{politician.uniqueDonorCount}</dd>
          </div>
          <div className="summary-stat">
            <dt>Date range</dt>
            <dd className="summary-value summary-range">
              {politician.firstDonationDate || politician.lastDonationDate
                ? `${formatDate(politician.firstDonationDate)} – ${formatDate(politician.lastDonationDate)}`
                : 'No donations recorded'}
            </dd>
          </div>
        </dl>
        <p className="source-note">
          Source: Electoral Commission regulated donations register
          {politician.dataFetchedAt && (
            <>, fetched <time dateTime={politician.dataFetchedAt}>
              {formatDate(politician.dataFetchedAt)}
            </time></>
          )}
          . Donations to a party are shown on the overview of every MP
          affiliated with that party.
        </p>
      </section>

      {/* FR-3: quick connection graph — centre node, labelled connections,
          colour legend, entity-type filter, pan/zoom, mobile top-five. */}
      <section aria-label="Connection graph">
        <ConnectionGraph politicianId={id!} />
      </section>

      {/* Story 3.1 (FR-9): voting record seeded from the Commons Votes API,
          filterable by issue/topic with absence counts. Keyed by id so the
          section remounts (fresh data, collapsed) when navigating between
          politicians. */}
      <VotingRecordSection key={id} politicianId={id!} />

      {/* Story 3.2 (FR-10): donor alignment analysis — proxy alignment against
          donors' attributed parties, threshold filter, 80%+ banners, breakdown.
          Keyed by id so it refetches per politician. */}
      <DonorAlignmentSection key={`alignment-${id}`} politicianId={id!} />

      <section className="top-donors" aria-label="Top donors">
        <h2>Top donors</h2>
        {politician.topDonors.length === 0 ? (
          <p className="empty-note">
            No registered donations found for this politician in the Electoral
            Commission register.
          </p>
        ) : (
          <ol className="donor-list">
            {politician.topDonors.map((donor) => (
              <li key={donor.donorId}>
                <article className="donor-card">
                  <h3 className="donor-name">
                    <Link
                      to={`/entity/${donor.entityType.toLowerCase()}/${encodeURIComponent(donor.donorId)}`}
                      state={{
                        fromPoliticianId: politician.id,
                        fromPoliticianName: politician.summary.name,
                      }}
                      className="donor-link"
                    >
                      {donor.donorName}
                    </Link>
                  </h3>
                  <span className={`entity-badge badge-${donor.entityType.toLowerCase()}`}>
                    {badgeLabel(donor.entityType)}
                  </span>
                  <p className="donor-amount">{formatAmount(donor.totalAmount)}</p>
                  <p className="donor-meta">
                    {donor.donorStatus && <span className="donor-status">{donor.donorStatus}</span>}
                    {donor.donationCount > 1 && (
                      <span className="donor-count">{donor.donationCount} donations</span>
                    )}
                    <span className="donor-date">Last: {formatDate(donor.lastDonationDate)}</span>
                  </p>
                </article>
              </li>
            ))}
          </ol>
        )}

        {!showAll && politician.uniqueDonorCount > 0 && (
          <button type="button" className="view-all-button" onClick={handleViewAll}>
            View all donations
          </button>
        )}
      </section>

      {showAll && (
        <section className="all-donations" aria-label="All donations" aria-busy={donationsLoading}>
          <div className="all-donations-header">
            <h2>All donations</h2>
            <button type="button" className="collapse-button" onClick={() => setShowAll(false)}>
              Hide full list
            </button>
          </div>

          {donationsLoading && <p className="status-message" role="status">Loading donations…</p>}
          {donationsError && <p className="status-message error" role="alert">{donationsError}</p>}

          {donationsPage && !donationsLoading && (
            <>
              {donationsPage.donations.length === 0 ? (
                <p className="empty-note">No donation records to show.</p>
              ) : (
                <>
                  <ul className="donation-table">
                    {donationsPage.donations.map((d: DonationRecord) => (
                      <li key={d.donationId} className="donation-row">
                        <span className="donation-row-main">
                          <Link
                            to={`/entity/${d.entityType.toLowerCase()}/${encodeURIComponent(d.donorId)}`}
                            className="donor-link"
                          >
                            {d.donorName}
                          </Link>
                          <span className={`entity-badge badge-${d.entityType.toLowerCase()}`}>
                            {badgeLabel(d.entityType)}
                          </span>
                          {d.viaParty && (
                            <span className="via-party" title="Donation received via an affiliated party">
                              via {d.viaParty}
                            </span>
                          )}
                        </span>
                        <span className="donation-row-amount">{formatAmount(d.amount)}</span>
                        <span className="donation-row-date">{formatDate(d.date)}</span>
                      </li>
                    ))}
                  </ul>

                  {donationsPage.totalPages > 1 && (
                    <nav className="pagination" aria-label="Donation pages">
                      <button
                        type="button"
                        disabled={donationsPage.page <= 1}
                        onClick={() => handlePageChange(donationsPage.page - 1)}
                      >
                        ← Previous
                      </button>
                      <span className="pagination-status">
                        Page {donationsPage.page} of {donationsPage.totalPages}
                        {' '}({donationsPage.total} donations)
                      </span>
                      <button
                        type="button"
                        disabled={donationsPage.page >= donationsPage.totalPages}
                        onClick={() => handlePageChange(donationsPage.page + 1)}
                      >
                        Next →
                      </button>
                    </nav>
                  )}
                </>
              )}
            </>
          )}
        </section>
      )}
    </div>
  );
}
