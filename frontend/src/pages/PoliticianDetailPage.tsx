import { useEffect, useState } from 'react';
import { useNavigate, useParams, useLocation } from 'react-router-dom';

export function PoliticianDetailPage() {
  const params = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const searchResults = location.state?.searchResults;
  const [politician, setPolitician] = useState<any>(null);

  useEffect(() => {
    if (params.id) {
      fetch(`/api/politicians/${params.id}`)
        .then(res => res.json())
        .then(data => setPolitician(data));
    } else if (searchResults && searchResults.length > 0) {
      navigate(`/politician/${searchResults[0].id}`, { replace: true });
    }
  }, [params.id, navigate, searchResults]);

  if (!politician) return <div>Loading politician details...</div>;

  return (
    <div className="detail-page">
      <h1>{politician.summary?.name}</h1>
      
      {/* Summary Card */}
      <div className="summary-card">
        <p><strong>Role:</strong> {politician.summary?.role}</p>
        <p><strong>Constituency:</strong> {politician.summary?.constituency}</p>
        <p><strong>Party:</strong> {politician.summary?.party}</p>
      </div>

      {/* Donation Overview - FR2 */}
      <section className="donation-overview">
        <h2>Donation Overview</h2>
        
        <div className="summary-stats">
          <p>Total Donations: <strong>{politician.totalDonationsReceived || '0'} GBP</strong></p>
          <p>Unique Donors: <strong>{politician.uniqueDonorCount || 0}</strong></p>
        </div>

        {politician.topDonors && politician.topDonors.length > 0 && (
          <div className="top-donors">
            <h3>Top Donors</h3>
            <ul>
              {politician.topDonors.map(donor => (
                <li key={donor.id}>
                  <a href={`/entity/${donor.entityType.toLowerCase()}/${donor.id}`}>
                    {donor.name} ({donor.entityType})
                  </a>
                  <span className="amount">£{donor.amount.toFixed(2)}</span>
                </li>
              ))}
            </ul>
          </div>
        )}
      </section>

      {/* Quick Connection Graph - FR3 */}
      <section className="connection-graph-section">
        <h2>Quick Connections</h2>
        <div id="quick-connection-graph" />
      </section>
    </div>
  );
}
