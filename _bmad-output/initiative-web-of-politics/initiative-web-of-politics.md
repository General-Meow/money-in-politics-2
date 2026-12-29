---
type: initiative
title: The Web of Politics
parent: none
okrs: []
sources: ["brief-web-of-politics-2026-06-06.md", "_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md"]
companions: []
risk: medium
---

<!-- Container contract: hold only the reconciled contract — Outcome, OKRs, verbatim Requirements, EARS Invariants, `Done when`, Boundaries, typed `References`, and `Notes`. Full story criteria (Given/When/Then) stay in the epic-map source. -->

# The Web of Politics

## Description

The Web of Politics turns UK political-finance data into a network citizens, journalists, and researchers can explore: who has given to whom, how those connections evolved, and what they mean for voting behaviour. When this initiative completes, any citizen can find who gave to their MP, journalists can investigate and export the network, and community contributions keep the map honest — all built on publicly disclosed data. Inputs: the project brief and the approved epic map (v1.2 — 6 epics, 34 stories, approved 2026-06-16).

## Outcome

UK citizens, journalists, and researchers can explore the real network of political money — donations, connections, and votes — and act on it with exported, validated data.

## OKRs

None defined. `epics.md` v1.2 defines no OKRs, so the `Done when` checks below have no target bands to bind to; see Notes.

## Requirements

Adopted from the epic map (`planning-artifacts/epics.md` v1.2); IDs are stable and never renumbered. The source writes `FR1`/`NFR1`; they are shown hyphenated (`FR-1`) because the ticket tool's ID grammar requires it — a 1:1 mapping, nothing renamed or renumbered. Full Given/When/Then story criteria live in the source file.

### Functional

- **FR-1 — Politician search:** The platform shall let a citizen search for any politician by name or constituency across all UK jurisdictions (Westminster, Scottish Parliament, Welsh Senedd, Northern Ireland Assembly, local councils).
- **FR-2 — Donation overview:** The platform shall display a donation overview for an MP or Member showing total amounts and a top donors list.
- **FR-3 — Quick connection graph:** The platform shall show a quick connection graph of a politician's immediate connections (family ties, top donors, current party affiliation).
- **FR-4 — Advanced graph exploration:** The platform shall provide advanced graph exploration with a zoomable pan/zoom network graph and entity-type filtering.
- **FR-5 — Timeline slider:** The platform shall support a timeline slider for historical data visualization.
- **FR-6 — Graph snapshot export:** The platform shall enable export of graph snapshots as JSON and GDV formats.
- **FR-7 — Relationship list download:** The platform shall enable downloading relationship lists for articles or research purposes.
- **FR-8 — Historical dataset export:** The platform shall enable export of historical datasets for academic analysis.
- **FR-9 — Voting analysis:** The platform shall provide voting analysis tools to compare politicians' votes across issues and topics.
- **FR-10 — Donor alignment:** The platform shall display donor alignment percentages for voting records, highlighting alignment at the 80% threshold.
- **FR-11 — Entity detail pages:** The platform shall create entity detail pages with deep dives into connected entities (company profiles, lobbying firm details).
- **FR-12 — Relationship timeline:** The platform shall show relationship timelines visualizing how connections between entities evolved over time.
- **FR-13 — Influence scores:** The platform shall calculate and display influence scores ranking politicians by donor concentration and connection diversity.
- **FR-14 — Responsive design:** The platform shall implement a fully responsive design for mobile devices with touch-friendly controls.
- **FR-15 — Community submissions:** The platform shall create a community submission portal for submitting missing connections, with required fields.
- **FR-16 — Moderation queue:** The platform shall build a moderation queue system in the admin panel to review and validate submissions.
- **FR-17 — Government ingestion:** The platform shall integrate automated ingestion from UK government websites (Parliament.uk, Electoral Commission, Companies House).
- **FR-18 — Pathfinding:** The platform shall enable entity-to-entity pathfinding to find relationships between any two entities, with customizable hop limits.
- **FR-19 — Validation transparency:** The platform shall create a validation transparency layer with a public feed of recent validations, corrections, and community contributions.
- **FR-20 — Entity-type filter:** The platform shall implement filter and search by entity type (companies, individuals, political parties).
- **FR-21 — Voting pattern comparison:** The platform shall provide the ability to compare voting patterns across politicians.
- **FR-22 — Historical donations:** The platform shall support deep dive into historical donation records from 2005 onwards.
- **FR-23 — Journalistic downloads:** The platform shall enable download of graph snapshots or relationship lists for journalistic use.

### Non-functional

- **NFR-1 — Performance:** The platform shall handle the historical dataset (2005–present) without degradation in query response times.
- **NFR-2 — Scalability:** The graph database shall support millions of relationships across multiple UK jurisdictions.
- **NFR-3 — Security:** The platform shall comply with GDPR requirements for handling publicly disclosed personal information about politicians and donors.
- **NFR-4 — Usability:** The interface shall be intuitive for concerned citizens with minimal training required.
- **NFR-5 — Accessibility:** The mobile-responsive design shall be fully functional on various device types (iOS, Android tablets, desktop browsers).
- **NFR-6 — Reliability:** Automated data ingestion pipelines shall have fallback mechanisms when government APIs change or become unavailable.
- **NFR-7 — Compliance:** For data scraping operations, the platform shall respect robots.txt and use official APIs first when available.
- **NFR-8 — Data integrity:** Historical datasets shall be validated for accuracy before export to researchers.
- **NFR-9 — Transparency:** Moderation queue status and validation statistics shall be visible to community moderators.
- **NFR-10 — Architecture:** The project shall be split into separate backend and frontend services, each with its own directory structure.
- **NFR-11 — Build system:** The backend service shall follow a basic Spring Boot project structure (Maven/Gradle) with a dedicated pom.xml or build.gradle file.
- **NFR-12 — Build isolation:** The frontend React application shall be built separately in its own directory with package.json and separate build tooling (Webpack/Vite).
- **NFR-13 — Docker images:** The backend and frontend services shall each be packaged into separate Docker images for independent deployment.

### UX design

- **UX-DR1 — Pan/zoom:** The graph visualization shall support smooth pan/zoom interactions for network exploration.
- **UX-DR2 — Minimal-click filtering:** Entity-type filtering shall work with minimal clicks (dropdown or filter panel).
- **UX-DR3 — Timeline feedback:** The timeline slider shall provide clear visual feedback when changing historical periods.
- **UX-DR4 — Responsive layout:** The responsive layout shall adapt from desktop to mobile views with appropriate breakpoint transitions.
- **UX-DR5 — Form validation:** The community submission form shall have clear validation messages and required field indicators.
- **UX-DR6 — Flagged context:** The moderation queue shall display flagged items with context about why they were flagged.

## Invariants

- **INV-1 — Public information only:** The platform shall display only publicly disclosed information about politicians and donors, and shall not display private contact details.
- **INV-2 — Source etiquette:** IF the platform accesses a government data source, THEN it shall respect robots.txt and use official APIs first when available.

## Done when

- A citizen searches a real UK politician by name or constituency and sees real donation totals and top donors (FR-1, FR-2 — the seed path proven end to end).
- The politician's quick connection graph and entity-type filter render real seeded data on desktop and mobile (FR-3, FR-20, UX-DR2, UX-DR4).
- A journalist exports graph snapshots (JSON/GDV), relationship lists, and historical datasets from real data (FR-6, FR-7, FR-8, FR-23).
- Voting comparison, donor alignment at the 80% threshold, and influence scores display for politicians with loaded data (FR-9, FR-10, FR-13, FR-21).
- A community submission passes through the moderation queue and a validated connection appears with source attribution (FR-15, FR-16, INV-1).
- Historical donation data from 2005 loads in batches and validates before export, and ingestion degrades gracefully when a government API fails (FR-22, NFR-1, NFR-6, NFR-8, INV-2).

## Boundaries

- Non-goal: handling non-public personal information — the platform works only with publicly disclosed data (NFR-3).
- Touch point: Neo4j, PostgreSQL, Redis — data stores the backend consumes and configures; owner: Epic 6.
- Touch point: UK government data sources (Parliament.uk, Electoral Commission, Companies House) — consumed via ingestion, never owned; owner: Epic 6.
- Touch point: Docker deployment (per-service images, compose) — owner: Epic 6.

## References

- brief — brief-web-of-politics-2026-06-06.md
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md (v1.2, approved 2026-06-16)

## Notes

- Decision: 2026-12-28 — Build order: Epic 1 first, folding a thin "load a minimal seed of real politician + donor data" into its opening story so the real-data → graph → UI path is proven on day one; the rest of Epic 6 weaves in as we go. Rejected: strict 1→6 order as written in `epics.md`; a dedicated data-foundation epic at the front.
- Decision: 2026-12-28 — Epic map adopted verbatim (6 epics, 34 stories, build order 1→6); epics 2–6 carry a whole-epic gate on Epic 1's foundation, as recorded in `tickets/tickets.toml`.
- Decision: 2026-12-28 — Requirement IDs normalized from the source's `FR1`/`NFR1` to `FR-1`/`NFR-1` (1:1, same numbers) because `tickets.py`'s declared-ID grammar does not accept bare `FR1`; forced by the tree check, not a scope change. The source `epics.md` keeps its notation and is never edited.
- Decision: 2026-12-29 — Coverage gap resolved at Epic 6 slicing: FR-22 (donations from 2005) is owned by Epic 6 story 6.2 and joins Epic 6's covers; FR-19 (validation transparency feed) stays parked until Epic 5's moderation queue ships — the feed renders moderation events, so it needs real data first; FR-17 (full automated ingestion from Parliament.uk, Electoral Commission, Companies House) stays parked — it is a product-scale decision, not a quality attribute, and Epic 6 story 6.4 hardens only the sources already in use.
- Parked: FR-17, FR-19 — see the coverage-gap Decision above; FR-22 is no longer parked.
- Decision: 2026-12-29 — Epic 6 grab-bag question closed: the 12 source stories were re-sliced into eight stories under the project story-size rules (approved by Paul); source Stories 6.1 and 6.9 are absorbed (see Epic 6's Notes).
- Decision: 2026-12-29 — Project story-size rules added to `_bmad/custom/rules.toml`: every refined story carries a size (small/medium/large/very-large) growing with complexity and work; the builder sets thinking level from it (small → off, medium → low, large/very-large → medium); and no refined story may exceed medium — large work splits before refinement. The 8 stories already built and in review are grandfathered at their true sizes (1.1, 2.1, 3.1 were large); splitting built work serves nobody.
- Decision: 2026-12-29 — Epics 4, 5, and 6 refined and sliced (approved by Paul): Epic 4 into 3 stories (detail-page core, connections deep dive, relationship timeline); Epic 5 into 4 (submission portal, queue review, validate/reject decisions, automated source checks — source Story 5.4 manual verification deferred); Epic 6 re-sliced into 8 (checkstyle kept, plus batch load, validate-before-merge, ingestion fallbacks, pipeline health, performance/responsive hold, GDPR/security, Docker verified).
- Open question: No success measures — `epics.md` defines no OKRs, so `Done when` checks have nothing to bind to; measured targets, if wanted, need John (`bmad-agent-pm`) in a fresh chat.