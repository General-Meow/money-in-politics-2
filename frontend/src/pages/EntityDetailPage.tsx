import { useEffect, useState } from 'react';
import { Link, useLocation, useParams } from 'react-router-dom';
import { EntityProfile, getEntityProfile } from '../services/api';
import './entity.css';

/** Router state passed when navigating here from a politician's page. */
interface EntityRouteState {
  fromPoliticianId?: string;
  fromPoliticianName?: string;
}

/** Map an entity type to a short badge label (FR-11 type badge). */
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
    case 'POLITICIAN':
      return 'Politician';
    default:
      return entityType || 'Donor';
  }
}

/** Human label for a connection's relationship type. */
function relationshipLabel(relationshipType: string): string {
  switch (relationshipType) {
    case 'donation':
      return 'Donation';
    case 'party_affiliation':
      return 'Party affiliation';
    default:
      return relationshipType;
  }
}

/** Format an ISO timestamp as a short date for attribution. */
function formatFetchedAt(value: string | null): string | null {
  if (!value) return null;
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return value;
  return new Intl.DateTimeFormat('en-GB', {
    day: 'numeric',
    month: 'short',
    year: 'numeric',
  }).format(parsed);
}

/**
 * Story 4.1 (FR-11): entity detail page — the profile surface for any
 * connected entity, reachable from a graph node or relationship link. Shows
 * name, type badge, key details, connections summary, source attribution and
 * external links; unknown entities get a not-found state; adapts below 768px
 * (UX-DR4). INV-1: only public information is displayed.
 */
export function EntityDetailPage() {
  const { type, id } = useParams<{ type: string; id: string }>();
  const location = useLocation();
  const routeState = (location.state ?? null) as EntityRouteState | null;

  const [profile, setProfile] = useState<EntityProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let cancelled = false;
    setLoading(true);
    setError(null);
    getEntityProfile(type!, id!)
      .then((data) => {
        if (cancelled) return;
        setProfile(data);
        setLoading(false);
      })
      .catch(() => {
        if (!cancelled) {
          setError('Could not load this entity. Please try again.');
          setLoading(false);
        }
      });
    return () => {
      cancelled = true;
    };
  }, [type, id]);

  if (loading) {
    return (
      <div className="entity-detail-page">
        <p className="status-message" role="status">Loading entity profile…</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="entity-detail-page">
        <p className="status-message error" role="alert">{error}</p>
      </div>
    );
  }

  if (!profile) {
    // Failure — Unknown entity: a not-found state, never a blank page.
    return (
      <div className="entity-detail-page">
        <nav className="entity-breadcrumbs" aria-label="Breadcrumb">
          <Link to="/">Home</Link>
          <span aria-hidden="true"> → </span>
          <span aria-current="page">Entity not found</span>
        </nav>
        <div className="entity-not-found" role="status">
          <h1>Entity not found</h1>
          <p>
            We don&apos;t have a profile for this entity. It may not be in the
            public data we seed, or the link may be out of date.
          </p>
          <Link to="/" className="entity-home-link">Back to home</Link>
        </div>
      </div>
    );
  }

  const fetchedAt = formatFetchedAt(profile.sourceFetchedAt);
  const politicianCount = profile.connections.filter((c) => c.entityType === 'POLITICIAN').length;
  const otherCount = profile.connections.length - politicianCount;

  return (
    <div className="entity-detail-page">
      <nav className="entity-breadcrumbs" aria-label="Breadcrumb">
        <Link to="/">Home</Link>
        {routeState?.fromPoliticianId && (
          <>
            <span aria-hidden="true"> → </span>
            <Link to={`/politician/${encodeURIComponent(routeState.fromPoliticianId)}`}>
              {routeState.fromPoliticianName ?? 'Politician'}
            </Link>
          </>
        )}
        <span aria-hidden="true"> → </span>
        <span aria-current="page">{profile.name}</span>
      </nav>

      <header className="entity-header">
        <span className={`entity-badge badge-${profile.entityType.toLowerCase()}`}>
          {badgeLabel(profile.entityType)}
        </span>
        <h1>{profile.name}</h1>
        {profile.donorStatus && (
          <p className="entity-detail-key">{profile.donorStatus}</p>
        )}
      </header>

      <section className="entity-section" aria-label="Connections summary">
        <h2>Connections</h2>
        {profile.connections.length === 0 ? (
          <p className="empty-note">
            No connections recorded for this entity yet.
          </p>
        ) : (
          <>
            <p className="entity-connections-summary">
              Connected to {politicianCount} politician{politicianCount === 1 ? '' : 's'}
              {otherCount > 0 && <> and {otherCount} other {otherCount === 1 ? 'entity' : 'entities'}</>}.
            </p>
            <ul className="entity-connections-list">
              {profile.connections.map((connection) => (
                <li key={`${connection.entityId}:${connection.relationshipType}`}>
                  {connection.entityType === 'POLITICIAN' ? (
                    <Link to={`/politician/${encodeURIComponent(connection.entityId)}`}>
                      {connection.entityName ?? connection.entityId}
                    </Link>
                  ) : (
                    <span>{connection.entityName ?? connection.entityId}</span>
                  )}
                  <span className="entity-connection-type">
                    {relationshipLabel(connection.relationshipType)}
                  </span>
                </li>
              ))}
            </ul>
          </>
        )}
      </section>

      {profile.externalLinks.length > 0 && (
        <section className="entity-section" aria-label="External links">
          <h2>External links</h2>
          <ul className="entity-external-links">
            {profile.externalLinks.map((link) => (
              <li key={link.url}>
                <a href={link.url} target="_blank" rel="noopener noreferrer">
                  {link.label}
                </a>
              </li>
            ))}
          </ul>
        </section>
      )}

      <footer className="entity-attribution">
        <h2>Source</h2>
        {profile.source ? (
          <p>
            {profile.source}
            {fetchedAt && <> — data fetched {fetchedAt}</>}
          </p>
        ) : (
          <p>Source not recorded for this entity.</p>
        )}
      </footer>
    </div>
  );
}