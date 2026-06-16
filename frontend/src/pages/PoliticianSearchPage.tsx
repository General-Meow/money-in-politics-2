import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

/**
 * Page: Politician Search - Citizen can search for any politician (FR1)
 * Epic 1: Citizen Explorer Foundation
 */
export function PoliticianSearchPage() {
  const [query, setQuery] = useState('');
  const navigate = useNavigate();

  const handleSearch = async () => {
    if (!query.trim()) return;
    
    try {
      const response = await fetch(`/api/politicians/search?query=${encodeURIComponent(query)}`);
      const data = await response.json();
      
      if (data.results && data.results.length > 0) {
        navigate(`/politician/${data.results[0].id}`, { state: { searchResults: data.results } });
      } else {
        alert('No politicians found.');
      }
    } catch (error) {
      console.error('Search failed:', error);
    }
  };

  return (
    <div className="search-page">
      <h1>Find a Politician</h1>
      <p className="subtitle">Search by politician name or constituency across all UK jurisdictions</p>
      
      <form onSubmit={(e) => { e.preventDefault(); handleSearch(); }}>
        <input
          type="text"
          placeholder="Search for politician (e.g., 'Smith' or 'Hampstead and Kilburn')"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          className="search-input"
          aria-label="Politician search query"
        />
        <button type="submit">Search</button>
      </form>

      <div className="quick-search-section mobile-hidden">
        <h3>Popular Searches</h3>
        <ul>
          <li><button onClick={() => { setQuery('Starmer'); handleSearch(); }}>Keir Starmer (Labour)</button></li>
          <li><button onClick={() => { setQuery('Kinnock'); handleSearch(); }}>Jim Kinnock (SNP)</button></li>
        </ul>
      </div>

      <div className="empty-state" style={{ display: 'none' }}>
        <h2>No politicians found</h2>
        <p>Try searching by politician name or constituency</p>
      </div>
    </div>
  );
}
