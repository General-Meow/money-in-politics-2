# The Web of Politics

A UK-wide network visualization platform mapping political finance relationships from Westminster to local councils. It reveals how politicians connect to donors through family ties, board seats, shared education, lobbying, campaign events, think tank memberships, media appearances, and social connections.

## Purpose & Problem

Political finance in the UK operates in an informationally asymmetric environment. Journalists and citizens lack access to a comprehensive, dynamic map of how politicians connect to donors — through family, board seats, shared education, lobbying networks, campaign events, social connections, think tank memberships, media appearances, and more. This complexity makes it difficult to hold power accountable or understand the motivations behind voting decisions.

## Vision

A world where every political transaction is visible, traceable, and understood — where the relationships that shape policy are no longer opaque but mapped in real-time for anyone willing to explore.

## Tech Stack

### Backend (Java Spring Boot + Neo4j)
- **Framework:** Java 17+ + Spring Boot
- **Graph Database:** Neo4j
- **Transactional Storage:** PostgreSQL
- **Caching:** Redis
- **Data Processing:** Apache Commons Text

### Frontend (React + TypeScript)
- **Framework:** React 18.2+ with TypeScript
- **Build Tool:** Vite
- **Visualization:** D3.js
- **State Management:** Zustand

### Infrastructure
- **Containerization:** Docker
- **Deployment:** Systemd service management

## Project Structure

```
money-in-politics-2/
├── backend-java/graph-core/     # Java Spring Boot backend
│   ├── src/main/java/com/moneyinpolitics/webofpolitics/
│   │   ├── application/         # Application layer
│   │   ├── controller/          # REST controllers (7 created)
│   │   ├── service/             # Service interfaces (6 created)
│   │   ├── model/               # Domain models
│   │   ├── repository/          # Repository interfaces (6 created)
│   │   └── config/              # Spring configuration files
│   ├── src/main/resources/      # application.properties
│   └── pom.xml                  # Maven build file
├── frontend/                     # React TypeScript frontend
│   ├── src/
│   │   ├── components/          # Reusable UI components
│   │   ├── pages/               # Page components (5 created)
│   │   ├── services/api.ts      # API service layer
│   │   └── types/               # TypeScript definitions
│   ├── package.json             # Node dependencies
│   └── vite.config.ts           # Vite configuration
├── docker/                       # Docker & deployment configs
│   ├── compose.yml              # Multi-container orchestration
│   ├── Dockerfile.backend       # Java backend container
│   └── Dockerfile.frontend      # React frontend container
├── schemas/                      # JSON schema definitions
└── _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md  # Complete epics & stories doc
```

## Quick Start

### Prerequisites
- Java Development Kit (JDK) 17+
- Node.js 18+
- Docker & Docker Compose (optional for local development)
- Maven or Gradle (for backend)

### Local Development

#### Backend Setup
```bash
cd backend-java/graph-core
mvn clean install

# Run in development mode
mvn spring-boot:run -Dspring-boot.run.profile=dev
```

#### Frontend Setup
```bash
cd frontend
npm install
npm run dev
```

### Docker Deployment
```bash
docker-compose up --build

# Access the application
# Graph visualization: http://localhost:3000 (frontend)
# API documentation: http://localhost:8080/api/swagger
# Neo4j browser: http://localhost:7474
# PostgreSQL admin: connect to postgres:5432 with password 'postgres'
```

## Epics Summary

This project implements **6 epics** covering all requirements from the brief:

| Epic | Stories | Focus Area | Key Features |
|------|---------|------------|--------------|
| 1. Citizen Explorer Foundation | 4 | Search & Discovery | Politician search, donation overview, quick connection graphs |
| 2. Journalist Investigation Toolkit | 7 | Data Export & Analysis | Graph exploration, timeline slider, export formats (JSON/GDV/CSV) |
| 3. Voting Analysis & Influence Scoring | 4 | Accountability Tools | Voting comparison, donor alignment %, influence scores |
| 4. Entity Detail Pages & Relationship Timeline | 3 | Deep Dives | Company profiles, relationship timelines, navigation history |
| 5. Community Engagement System | 4 | Data Quality | Community submissions, moderation queue, validation feed |
| 6. Platform Quality & Accessibility | 12 | Reliability & Compliance | Performance, security (GDPR), scalability, monitoring |

Total: **34 stories** across **6 epics**, all with complete Given/When/Then acceptance criteria.

## Requirements Coverage

### Functional Requirements (FRs): All 23 Covered
- FR1-3: Citizen search and exploration
- FR4-8, 18, 20, 23: Journalist tools and export capabilities
- FR9-10, 21, 13: Voting analysis and influence metrics
- FR11-12: Entity deep dives and timelines
- FR15-16, 19: Community engagement
- FR14: Mobile responsiveness

### Non-Functional Requirements (NFRs): All 13 Addressed
- NFR1-NFR3: Performance, scalability, security (GDPR)
- NFR4-NFR6: Usability, accessibility, reliability
- NFR7-NFR9: Compliance, data integrity, transparency
- NFR10-NFR13: Architecture, build system isolation, Docker images

## Contributing to Data

As a community member, you can submit missing connections through the submission portal. Each contribution undergoes moderation and validation before being published.

## License

This project is developed for The Web of Politics initiative. All publicly disclosed information is displayed in compliance with GDPR regulations for UK data subjects.

---

*Brief created by Paul on 2026-06-06 through BMAD coaching session.*
*Epics & Stories generated by BMAD Create Epics and Stories skill.*
