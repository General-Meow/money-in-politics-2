import { useEffect, useState } from 'react';
import { useParams, useNavigate } from 'react-router-dom';

/**
 * Page: Entity Detail - Comprehensive profiles for companies, lobbying firms (Epic 4)
 */
export function EntityDetailPage() {
  const params = useParams();
  const navigate = useNavigate();
  const [entity, setEntity] = useState<any>(null);
  const [timelineData, setTimelineData] = useState<any[]>([]);

  useEffect(() => {
    fetch(`/api/entities/profile/${params.type}/${params.id}`)
      .then(res => res.json())
      .then(data => setEntity(data));

    fetch(`/api/entities/relationships/${params.type}/${params.id}/timeline`)
      .then(res => res.json())
      .then(data => setTimelineData(data));
  }, [params]);

  if (!entity) return <div>Loading entity profile...</div>;

  return (
    <div className="entity-detail-page">
      <h1>{entity.name} ({entity.type})</h1>
      
      {/* Profile info */}
      <div className="profile-section">
        <p><strong>Industry:</strong> {entity.industrySector}</p>
        <p><strong>Location:</strong> {entity.headquartersLocation}</p>
        
        {/* External links */}
        <a href={entity.website} target="_blank" rel="noopener noreferrer">
          Company Website
        </a>
      </div>

      {/* Connections list */}
      <section className="connections-section">
        <h2>Connected Entities</h2>
        <ul>
          {entity.connections?.map((conn: any) => (
            <li key={conn.id}>
              <a href={`/entity/${conn.entityType.toLowerCase()}/${conn.id}`}>
                {conn.name} ({conn.relationshipType})
              </a>
            </li>
          ))}
        </ul>
      </section>

      {/* Relationship Timeline - FR12 */}
      <section className="timeline-section">
        <h2>Relationship Timeline</h2>
        {timelineData.map((entry) => (
          <div key={entry.id} className="timeline-entry">
            <span>{entry.startDate}</span>
            <span>–</span>
            <span>{entry.endDate || 'Present'}</span>
            <p>{entry.description}</p>
          </div>
        ))}
      </section>
    </div>
  );
}
