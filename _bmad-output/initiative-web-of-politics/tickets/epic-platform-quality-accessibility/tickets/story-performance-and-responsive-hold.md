---
tracker_id: ""
id: 6
type: story
title: "The platform holds performance and responsive usability at historical scale"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-1", "NFR-2", "NFR-4", "NFR-5", "FR-14", "UX-DR4"]
okrs: []
invariants: []
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/config/RedisConfig.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/config/Neo4jConfig.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/GraphController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/impl/GraphServiceImpl.java", "frontend/src/pages/PoliticianDetailPage.tsx", "frontend/src/pages/GraphExplorationPage.tsx"]
after: [2]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# The platform holds performance and responsive usability at historical scale

## Description

One verification journey with two halves: under the historical dataset the platform
stays fast — indexed queries, Redis caching, streamed large exports — and across
every built surface it stays usable: layouts adapt across mobile, tablet, and desktop
breakpoints with touch-friendly controls, and the interface needs no training. This
story discharges the responsive requirement (source Story 6.1) that the Epic 1–3
stories verified per-surface, now verified platform-wide.

## Requirements

- **NFR-1 — Performance:** WHEN the historical dataset (2005–present) is loaded, the platform shall handle queries without degradation in response times, using indexes and caching.
- **NFR-2 — Scalability:** WHEN the graph database holds large relationship volumes across UK jurisdictions, graph queries and rendering shall remain responsive with progressive loading.
- **NFR-4 — Usability:** WHEN a concerned citizen uses any built surface, the interface shall be operable without training.
- **FR-14 — Responsive design / NFR-5 — Accessibility:** WHEN a citizen accesses any built surface on iOS, Android, tablet, or desktop, the platform shall adapt the layout across breakpoints with interactive controls meeting touch-target sizes.
- **UX-DR4 — Responsive layout:** WHEN the viewport is below 768px, built surfaces shall adapt from desktop to mobile views with appropriate breakpoint transitions.
- **Failure — Large export:** IF an export exceeds 50,000 records, THEN the platform shall process it in the background with progress rather than blocking the interface or timing out.

## Invariants & Boundaries

- Binding invariants: none beyond the epic's
- Must not change: any built feature's behavior — this story verifies and tunes, it does not redesign.
- Depends on: story 2 (the historical dataset to hold up under).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NFR-1 / NFR-2 | seeded historical dataset; search + graph queries | response times hold; renders progressive | Live app + scripted timing check |
| NFR-4 | a new user walks search → detail → graph | surfaces operable without guidance | Live app UI check |
| FR-14 / NFR-5 / UX-DR4 | view built surfaces at 375px, 768px, desktop | layouts adapt; touch targets ≥ 44×48 on touch viewports | Live app UI checks at each breakpoint |
| Failure — large export | request >50k-record export | background processing with progress; UI unblocked | Automated test + live check |

Verify: on the seeded stack at historical scale, politician search and graph
exploration meet their response times; a >50k-record export streams with progress;
at 375px, 768px, and desktop the detail, exploration, and submission surfaces adapt
with touch-friendly controls.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 6.1 and 6.2 Given/When/Then

## Notes

- Risk rationale: medium — verification and tuning across built surfaces; the risk is a false "it's fine" where a surface actually regressed at scale.
- Assumption: response-time targets are the source's (search within 1s cached / 3s uncached, graph render under 2s) measured on the seeded Docker stack; if historical-scale seeding is infeasible at build time, the builder records the measured scale as NOT VERIFIED rather than lowering the bar silently.
