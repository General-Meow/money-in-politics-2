---
tracker_id: ""
type: epic
title: "Platform Quality & Accessibility"
parent: "initiative-web-of-politics"
covers: ["FR-14", "NFR-1", "NFR-2", "NFR-3", "NFR-4", "NFR-5", "NFR-6", "NFR-7", "NFR-8", "NFR-9", "NFR-10", "NFR-11", "NFR-12", "NFR-13", "UX-DR4"]
okrs: []
invariants: ["INV-1", "INV-2"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: ["epic-citizen-explorer-foundation"]
refined: false
risk: high
---

# Platform Quality & Accessibility

## Description

The platform is fast, GDPR-compliant, accessible on every device, and operationally honest: responsive design, performance at historical scale, ingestion with fallbacks, batch historical loading, data validation, monitoring with alerts, security scanning, and separate Docker images for backend and frontend.

## Outcome

Users get a responsive, privacy-respecting platform on any device, and operators get data pipelines that fail loudly and recover gracefully.

## OKRs

None defined at this altitude; see the initiative's Notes.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.
- **INV-2 — Source etiquette:** IF the platform accesses a government data source, THEN it shall respect robots.txt and use official APIs first when available.

## Done when

- Layout adapts across breakpoints with touch-friendly controls on iOS, Android, tablets, and desktop (FR-14, NFR-5, UX-DR4).
- Query response times hold on the 2005–present dataset at scale (NFR-1, NFR-2).
- Only publicly disclosed information displays; GDPR measures and consent are in place (NFR-3, INV-1).
- Historical datasets load in batches with validation before export (NFR-8).
- Ingestion degrades gracefully with fallbacks and alerting when a government API fails (NFR-6, NFR-7, INV-2).
- Backend and frontend build and deploy as separate Docker images (NFR-10–NFR-13).

## Boundaries

- Non-goal: citizen-facing features owned by Epics 1–5; this epic applies quality attributes across them.
- Touch point: Neo4j, PostgreSQL, Redis — configured here, owned by the backend services.

## References

- parent — _bmad-output/initiative-web-of-politics/initiative-web-of-politics.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, section Epic 6

## Notes

- Decision: 2026-12-28 — Inherited from the initiative: the rest of Epic 6 weaves in as we go; its data-foundation stories (ingestion fallbacks 6.4, historical loading 6.7) pull forward to interleave with earlier epics rather than land last.
- Open question: Epic 6 is a grab bag — 12 stories span real features, data foundation, and infra; lean is to adopt as-is and split only if it bites during slicing. Also carries the flagged coverage gaps (FR-17, FR-19, FR-22). Owner: Sofia.