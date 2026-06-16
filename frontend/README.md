# The Web of Politics - Frontend Application

React + TypeScript frontend for the UK political finance network visualization platform.

## Tech Stack

- **Framework:** React 18.2+ with TypeScript
- **Build Tool:** Vite
- **State Management:** Zustand (server state)
- **Routing:** React Router v6
- **Data Visualization:** D3.js

## Project Structure

```
src/
├── components/      # Reusable UI components
├── pages/           # Page components
│   ├── PoliticianSearchPage.tsx     # Search results (Epic 1)
│   ├── PoliticianDetailPage.tsx     # Detail views (Epic 1, 2)
│   ├── GraphExplorationPage.tsx     # Advanced graph tools (Epic 2)
│   ├── EntityDetailPage.tsx         # Deep dive profiles (Epic 4)
│   └── CommunitySubmissionsPage.tsx # Moderation queue (Epic 5)
├── services/        # API calls to backend
└── types/           # TypeScript type definitions
```

## Epics Covered

### Epic 1: Citizen Explorer Foundation
- PoliticianSearchPage: Search by name or constituency (FR1)
- PoliticianDetailPage: View donations and connections (FR2, FR3)

### Epic 2: Journalist Investigation Toolkit
- GraphExplorationPage with pan/zoom, timeline slider, export tools (FR4-8)

### Epic 4: Entity Detail Pages & Relationship Timeline
- EntityDetailPage: Company/lobbying firm profiles and timelines (FR11, FR12)

### Epic 5: Community Engagement System
- CommunitySubmissionsPage: Moderation queue and validation feed (FR15, FR16, FR19)

## Getting Started

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build
```

The app is ready to connect to the backend API at `http://localhost:8080`.
