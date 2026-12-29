import React, { useCallback, useRef, useState } from 'react';
import { getVotingRecords, VotingRecordItem, VotingRecordResponse } from '../services/api';
import './voting-record.css';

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

/**
 * Story 3.1 (FR-9): voting record on the politician detail page — division
 * votes seeded from the Commons Votes API, filterable by issue/topic, with
 * absence counts per topic. On mobile the table keeps its header fixed while
 * rows scroll vertically and outcomes show as icons (UX-DR4).
 */
export function VotingRecordSection({ politicianId }: { politicianId: string }) {
  const [open, setOpen] = useState(false);
  const [data, setData] = useState<VotingRecordResponse | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [topic, setTopic] = useState('');
  // Sequence guard: only the most recent request may publish results.
  const latestRequest = useRef(0);

  const load = useCallback(async () => {
    const requestId = ++latestRequest.current;
    setLoading(true);
    setError(null);
    try {
      const result = await getVotingRecords(politicianId);
      if (requestId === latestRequest.current) {
        setData(result);
      }
    } catch {
      if (requestId === latestRequest.current) {
        setError('Could not load voting records. Please try again.');
      }
    } finally {
      if (requestId === latestRequest.current) {
        setLoading(false);
      }
    }
  }, [politicianId]);

  const handleToggle = () => {
    const next = !open;
    setOpen(next);
    if (next && !data && !loading) {
      load();
    }
  };

  const records: VotingRecordItem[] = data
    ? topic
      ? data.records.filter((r) => r.topic === topic)
      : data.records
    : [];
  const absentCount = records.filter((r) => r.outcome === 'ABSENT').length;

  return (
    <section className="voting-record" aria-label="Voting record">
      <div className="voting-record-header">
        <h2>Voting record</h2>
        <button type="button" className="view-all-button" onClick={handleToggle} aria-expanded={open}>
          {open ? 'Hide voting record' : 'View Voting Record'}
        </button>
      </div>

      {open && (
        <div className="voting-record-body" aria-busy={loading}>
          {loading && <p className="status-message" role="status">Loading voting record…</p>}
          {error && <p className="status-message error" role="alert">{error}</p>}

          {data && !loading && (
            data.records.length === 0 ? (
              <p className="empty-note">No voting records available for this politician.</p>
            ) : (
              <>
                <div className="vote-filter">
                  <label htmlFor={`vote-topic-${politicianId}`}>Issue / topic</label>
                  <select
                    id={`vote-topic-${politicianId}`}
                    value={topic}
                    onChange={(e) => setTopic(e.target.value)}
                  >
                    <option value="">All topics</option>
                    {data.topics.map((t) => (
                      <option key={t} value={t}>
                        {t}
                      </option>
                    ))}
                  </select>
                </div>

                {topic && absentCount > 0 && (
                  <p className="absence-note">
                    Absent from {absentCount} of {records.length} votes on this topic
                  </p>
                )}

                <div className="vote-table-scroll">
                  <table className="vote-table">
                    <thead>
                      <tr>
                        <th scope="col">Bill / division</th>
                        <th scope="col">Topic</th>
                        <th scope="col">Outcome</th>
                        <th scope="col">Date</th>
                      </tr>
                    </thead>
                    <tbody>
                      {records.map((r) => (
                        <tr key={r.divisionId}>
                          <td className="vote-title">{r.title}</td>
                          <td>
                            <span className="topic-pill">{r.topic}</span>
                          </td>
                          <td>
                            <span className={`vote-outcome outcome-${r.outcome.toLowerCase()}`}>
                              <span aria-hidden="true">{OUTCOME_ICON[r.outcome] ?? '?'}</span>{' '}
                              {OUTCOME_LABEL[r.outcome] ?? r.outcome}
                            </span>
                          </td>
                          <td className="vote-date">{formatDate(r.voteDate)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>

                <p className="source-note">
                  Source: Commons Votes API (Open Parliament Licence)
                  {data.dataFetchedAt && (
                    <>
                      , fetched{' '}
                      <time dateTime={data.dataFetchedAt}>{formatDate(data.dataFetchedAt)}</time>
                    </>
                  )}
                  . Topic categories are assigned from division titles.
                </p>
              </>
            )
          )}
        </div>
      )}
    </section>
  );
}
