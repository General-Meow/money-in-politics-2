import { Routes, Route } from 'react-router-dom';
import { PoliticianSearchPage } from './pages/PoliticianSearchPage';
import { PoliticianDetailPage } from './pages/PoliticianDetailPage';
import { GraphExplorationPage } from './pages/GraphExplorationPage';
import { EntityDetailPage } from './pages/EntityDetailPage';
import { CommunitySubmissionsPage } from './pages/CommunitySubmissionsPage';
import { InfluenceRankingsPage } from './pages/InfluenceRankingsPage';
import { ComparePoliticiansPage } from './pages/ComparePoliticiansPage';

function App() {
  return (
    <div className="app-container">
      <Routes>
        {/* Citizen Explorer Foundation - Epic 1 */}
        <Route path="/" element={<PoliticianSearchPage />} />
        <Route path="/politician/:id" element={<PoliticianDetailPage />} />
        
        {/* Entity Detail Pages - Epic 4 */}
        <Route path="/entity/:type/:id" element={<EntityDetailPage />} />
        
        {/* Journalist Investigation Toolkit - Epic 2 */}
        <Route path="/graph/explore" element={<GraphExplorationPage />} />
        
        {/* Community Engagement System - Epic 5 */}
        <Route path="/community/submissions" element={<CommunitySubmissionsPage />} />

        {/* Voting Analysis & Influence Scoring - Epic 3 */}
        <Route path="/influence" element={<InfluenceRankingsPage />} />
        <Route path="/compare" element={<ComparePoliticiansPage />} />
      </Routes>
    </div>
  );
}

export default App;
