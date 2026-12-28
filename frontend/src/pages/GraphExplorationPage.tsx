import { ExploreGraph } from '../components/ExploreGraph';
import './graph-exploration.css';

/**
 * Page: Graph Exploration — advanced multi-node exploration view with
 * pan/zoom and a timeline slider (Story 2.1). Export controls arrive with
 * Story 2.2; pathfinding and advanced filters with Story 2.3.
 */
export function GraphExplorationPage() {
  return (
    <div className="graph-exploration-page">
      <h1>Graph Exploration</h1>
      <p className="graph-exploration-intro">
        Explore the network graph around any politician: pan and zoom the
        graph, then use the timeline to see which connections were active in
        a given year.
      </p>
      <ExploreGraph />
    </div>
  );
}
