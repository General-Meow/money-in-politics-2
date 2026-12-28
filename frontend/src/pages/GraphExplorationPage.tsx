import { useEffect, useState } from 'react';
import './graph-exploration.css';

/**
 * Page: Graph Exploration - Advanced graph with pan/zoom and timeline slider (Epic 2)
 */
export function GraphExplorationPage() {
  const [centerNode, setCenterNode] = useState<string>('');
  const [selectedEntity, setSelectedEntity] = useState<any>(null);

  useEffect(() => {
    // Load graph for center node
    if (selectedEntity) {
      fetch(`/api/graph/explore/${selectedEntity.id}`)
        .then(res => res.json())
        .then(data => console.log('Graph data loaded:', data));
    }
  }, [selectedEntity]);

  return (
    <div className="graph-exploration-page">
      <h1>Graph Exploration</h1>
      
      {/* Center node selection */}
      <div className="center-node-selector">
        <label htmlFor="center-node">Center the graph on:</label>
        <input
          type="text"
          id="center-node"
          placeholder="Politician name or ID"
          onChange={(e) => setCenterNode(e.target.value)}
          className="search-input"
        />
        <button onClick={() => { /* Load graph */ }}>Load Graph</button>
      </div>

      {/* Graph container for D3.js visualization (UX-DR1) */}
      <div id="graph-container">
        <canvas id="network-graph"></canvas>
      </div>

      {/* Timeline Slider - FR5, UX-DR3 */}
      <div className="timeline-controls">
        <h3>Historical View</h3>
        <input type="range" min="2005" max={new Date().getFullYear()} />
        <span>Timeline slider: 2005 - Present</span>
      </div>

      {/* Export options */}
      <button className="btn-primary" onClick={() => { /* TODO Epic 2: export graph snapshot */ }}>Export Graph (JSON/GDV)</button>
    </div>
  );
}
