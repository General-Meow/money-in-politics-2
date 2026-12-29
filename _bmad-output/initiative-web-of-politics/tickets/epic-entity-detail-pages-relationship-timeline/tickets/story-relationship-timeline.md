---
tracker_id: ""
id: 3
type: story
title: "Researchers see how an entity's relationships evolved over time"
parent: "epic-entity-detail-pages-relationship-timeline"
covers: ["FR-12", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/EntityDetailsController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/RelationshipTimeline.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/dto/TimelineData.java", "frontend/src/pages/EntityDetailPage.tsx", "frontend/src/services/api.ts"]
after: [1]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Researchers see how an entity's relationships evolved over time

## Description

Every relationship an entity has gets a timeline: each connection shown with its
start date, end date or "Present", and duration, filterable by relationship type and
by date range, paginated when long, and stacked vertically on mobile. This is the
epic's FR-12 journey — how connections formed, persisted, and dissolved.

## Requirements

- **FR-12 — Timeline:** WHEN a user opens the relationship timeline for an entity, the platform shall show each connection with a start date, an end date or a "Present" indicator, and the duration spanned.
- **FR-12 — Type filter:** WHEN a user filters the timeline by relationship type, the platform shall show only connections of the selected type.
- **FR-12 — Date-range filter:** WHEN a user sets a start and end date on the timeline, the platform shall show only relationships active within that period.
- **FR-12 — Pagination:** WHEN an entity has more than 10 connections on its timeline, the platform shall paginate or "Load more" the list and show the total count.
- **UX-DR4 — Mobile:** WHEN the viewport is below 768px, the timeline shall render as a vertical stack of connection cards with prominent date badges.
- **Failure — No dated connections:** IF an entity has no dated connections, THEN the platform shall show an empty state instead of a blank timeline.
- **INV-1 — Public information only:** the timeline shall display only publicly disclosed information and shall not display private contact details.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the entity detail page core (story 1) profile surface.
- Depends on: story 1 (the timeline is reached from the detail page).

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-12 timeline | open a seeded MP's timeline | connections with start, end/Present, duration | Live app UI check |
| FR-12 type filter | select one relationship type | only that type shown | Live app UI check |
| FR-12 date range | set a start/end range | only relationships active in range shown | Live app UI check |
| FR-12 pagination | entity with >10 connections | Load more / pagination with total count | Live app UI check |
| Failure — none | entity with no dated connections | empty state | Automated test + live check |
| UX-DR4 | viewport < 768px | vertical stack of cards, tappable date badges | Live app UI check at mobile viewport |

Verify: with the seed loaded, open a seeded MP's relationship timeline: dated
connections render with durations; the type and date-range filters narrow the list;
an entity with no connections shows the empty state; at 375px the timeline is a
vertical stack.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-entity-detail-pages-relationship-timeline/epic-entity-detail-pages-relationship-timeline.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 4.2 Given/When/Then

## Notes

- Risk rationale: medium — a new view over existing seeded relationship data; date semantics are the main correctness risk.
- Assumption: seeded relationships carry start/end dates (donation dates, board-seat ranges from the seed); where a source gives no end date, the timeline shows "Present" — the builder verifies against the actual seed shape at build time.
