---
tracker_id: ""
type: epic
title: "Platform Quality & Accessibility"
parent: "initiative-web-of-politics"
covers: ["FR-14", "FR-22", "NFR-1", "NFR-2", "NFR-3", "NFR-4", "NFR-5", "NFR-6", "NFR-7", "NFR-8", "NFR-9", "NFR-10", "NFR-11", "NFR-12", "NFR-13", "UX-DR4"]
okrs: []
invariants: ["INV-1", "INV-2"]
sources: ["_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
after: ["epic-citizen-explorer-foundation"]
refined: true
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

## Requirements

Adopted from the parent initiative — the parent lines are this epic's only input, kept verbatim (no elicitation), plus FR-22 folded in from the initiative's parked coverage gap (Decision 2026-12-29). Full Given/When/Then criteria live in `planning-artifacts/epics.md` Epic 6 stories; source Stories 6.1 (responsive) and 6.9 (testing strategy) are absorbed — see Notes.

- **FR-14 — Responsive design:** WHEN a citizen accesses any built surface, the platform shall adapt the layout across breakpoints with touch-friendly controls.
- **FR-22 — Historical donations:** WHEN historical data is loaded, the platform shall support batch loading of donation records from 2005 onwards.
- **NFR-1 — Performance:** WHEN the historical dataset (2005–present) is loaded, the platform shall handle it without degradation in query response times.
- **NFR-2 — Scalability:** WHEN the graph database holds large relationship volumes across UK jurisdictions, graph queries and rendering shall remain responsive.
- **NFR-3 — Security:** WHEN the platform handles publicly disclosed personal information about politicians and donors, it shall comply with GDPR requirements.
- **NFR-4 — Usability:** WHEN a concerned citizen uses any surface, the interface shall be intuitive with minimal training required.
- **NFR-5 — Accessibility:** WHEN the design is responsive, it shall be fully functional on iOS, Android tablets, and desktop browsers.
- **NFR-6 — Reliability:** WHEN an automated ingestion pipeline meets a government API change or outage, the platform shall have fallback mechanisms and shall alert on failure.
- **NFR-7 — Compliance:** WHEN the platform performs data scraping, it shall respect robots.txt and use official APIs first when available.
- **NFR-8 — Data integrity:** WHEN historical datasets are exported to researchers, the platform shall have validated them for accuracy before export.
- **NFR-10 — Architecture:** WHEN the project builds, the backend and frontend shall be separate services, each with its own directory structure.
- **NFR-11 — Build system:** WHEN the backend builds, it shall follow the Spring Boot project structure with its own build file.
- **NFR-12 — Build isolation:** WHEN the frontend builds, it shall build separately in its own directory with its own build tooling.
- **NFR-13 — Docker images:** WHEN release images are built, the backend and frontend shall each be packaged into a separate Docker image for independent deployment.
- **UX-DR4 — Responsive layout:** WHEN the viewport is below 768px, built surfaces shall adapt from desktop to mobile views with appropriate breakpoint transitions.
- **Failure — API outage:** IF a government API fails, THEN ingestion shall degrade gracefully with cached or partial data and raise an alert rather than fail silently.
- **Failure — Validation failure:** IF historical records fail validation, THEN the platform shall exclude them from the export and report them with reasons rather than exporting unvalidated data.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **1** | Java sources pass Google checkstyle, enforced as a build gate (existing entry; pre-dates this re-slice) | NFR-11 | — | — |
| **2** | Batch historical load — chunks from 2005 with progress and batch logs (source Story 6.7) | FR-22 | — | — |
| **3** | Validate before merge — stage, validate, dedup-merge; quality report gates export (source Story 6.5) | NFR-8 | — | — |
| **4** | Ingestion fallbacks — cache within TTL, fallback chain, partial data (source Story 6.4) | NFR-6, NFR-7 | INV-1, INV-2 | — |
| **5** | Pipeline health and alerts — failure metrics, alerting, last-success visibility (source Stories 6.10, 6.12) | NFR-6 | — | — |
| **6** | Performance and responsive hold at scale — query/render times on the historical dataset; responsive and usable across built surfaces (source Stories 6.1, 6.2) | NFR-1, NFR-2, NFR-4, NFR-5, FR-14, UX-DR4 | — | — |
| **7** | GDPR and security posture — public-only enforcement, submission terms, cookie consent, OWASP scan gate (source Stories 6.3, 6.11) | NFR-3 | INV-1 | — |
| **8** | Docker packaging verified — separate images build and run independently (source Story 6.8; mostly exists) | NFR-10, NFR-11, NFR-12, NFR-13 | — | — |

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

- Decision: 2026-12-28 — Inherited from the initiative: the rest of Epic 6 weaves in as we go; its data-foundation stories (ingestion fallbacks 6.4, historical loading 6.7) pull forward to interleave with earlier epics rather than land last. Confirmed by the 2026-12-29 re-slice: the table order of entries is the weave-in order.
- Decision: 2026-12-29 — Epic 6 re-sliced into eight stories (approved by user), superseding the "adopt the 12 source stories as-is" lean: the source stories are horizontal topics and several duplicate built reality — source Story 6.1 (responsive) is discharged by the UX-DR4 clauses in the Epic 1–3 stories plus story 6.6's verification; source Story 6.9 (testing strategy) is absorbed by the team TDD rule and per-story tests; source Stories 6.10/6.12 fold into 6.5 and 6.6. Rejected: adopting the 12 source stories verbatim.
- Decision: 2026-12-29 — Sizing per the project story-size rules (`_bmad/custom/rules.toml`): no story may exceed medium; 6.8 is small, the rest medium.
- Decision: 2026-12-29 — Coverage gap resolved at this slicing (initiative open question closed): FR-22 is owned by story 6.2 and joins this epic's covers; FR-19 stays parked until Epic 5 ships (the feed renders moderation events, so it needs real data first); FR-17 stays parked — full automated ingestion from Parliament.uk, Electoral Commission, and Companies House is a product-scale decision, not a quality attribute.
- Parked: NFR-9 — satisfied by Epic 5's moderation queue (story 5.2 shows pending status, counters, and flagged context); no separate quality story needed.
- Parked: FR-17, FR-19 — see the coverage-gap Decision above.