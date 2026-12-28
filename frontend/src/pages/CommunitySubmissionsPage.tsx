import { useEffect, useState } from 'react';
import './community.css';

/**
 * Page: Community Submissions - View and manage community contributions (Epic 5)
 */
export function CommunitySubmissionsPage() {
  const [submissions, setSubmissions] = useState<any[]>([]);
  const [filter, setFilter] = useState<string>('pending');

  useEffect(() => {
    fetch(`/api/community/moderation/queue?status=${filter}`)
      .then(res => res.json())
      .then(data => setSubmissions(data.queueItems || []));
  }, [filter]);

  return (
    <div className="community-page">
      <h1>Community Submissions</h1>
      
      {/* Filter buttons */}
      <div className="filter-buttons">
        <button 
          className={filter === 'pending' ? 'active' : ''}
          onClick={() => setFilter('pending')}
        >Pending Review</button>
        <button 
          className={filter === 'flagged' ? 'active' : ''}
          onClick={() => setFilter('flagged')}
        >Flagged</button>
      </div>

      {/* Submission queue */}
      <div className="submission-list">
        {submissions.map(item => (
          <div key={item.id} className={`submission-item ${item.isFlagged ? 'flagged' : ''}`}>
            <h4>{item.sourceEntityName} → {item.targetEntityName}</h4>
            <p><strong>Type:</strong> {item.relationshipType}</p>
            <p><strong>Evidence:</strong> {item.evidence}</p>
            <button onClick={() => { /* TODO Epic 5: review submission */ }}>Review</button>
          </div>
        ))}
      </div>

      {/* Validation transparency feed - FR19 */}
      <section className="validation-feed-section">
        <h2>Recent Validations & Corrections</h2>
        <ul>
          <li><strong>Validated:</strong> Connection between Entity A and B</li>
          <li><strong>Corrected:</strong> Updated donation record for Politician X</li>
        </ul>
      </section>
    </div>
  );
}
