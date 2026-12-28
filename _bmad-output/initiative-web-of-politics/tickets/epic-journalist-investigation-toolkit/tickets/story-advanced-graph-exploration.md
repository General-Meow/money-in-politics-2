---
tracker_id: ""
id: 1
type: story
title: "Journalists explore the network graph with pan, zoom and a timeline"
parent: "epic-journalist-investigation-toolkit"
covers: ["FR-4", "FR-5", "UX-DR1", "UX-DR3", "UX-DR4"]
okrs: []
invariants: ["INV-1"]
context: ["backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/controller/GraphController.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/GraphService.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/repository/RelationshipRepository.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/model/GraphData.java", "frontend/src/pages/GraphExplorationPage.tsx", "frontend/src/pages/graph-exploration.css", "frontend/src/components/ConnectionGraph.tsx", "frontend/src/services/api.ts", "frontend/package.json"]
after: ["1.2"]
assignee: ""
refined: true
hitl: false
risk: high
---

# Journalists explore the network graph with pan, zoom and a timeline

## Description

Main point: on an advanced exploration view, a journalist sees the network graph for a centre entity and navigates it with pan and zoom, then slices it by time with a timeline slider.

- **Pan/zoom:** dragging pans the graph; wheel and pinch zoom between 25% and 400%, with the zoom level displayed; clicking a node centres the view on that entity.
- **Timeline:** a horizontal slider shows 2005–present; moving it updates the visible connections to the selected period and shows the selected date.
- **Mobile:** pinch zooms, single-finger drag pans, and tapping a node does not trigger accidental zoom.

## Requirements

- **FR-4 — Pan:** WHEN a journalist drags on the advanced graph, the platform shall pan the graph in the direction dragged.
- **FR-4 — Zoom bounds:** WHEN a journalist zooms, the platform shall clamp the zoom between 25% and 400% and shall display the current zoom level as a percentage.
- **FR-4 — Zoom smoothness:** WHEN a journalist zooms in or out, the platform shall zoom smoothly and shall keep node labels readable.
- **FR-4 — Node centre:** WHEN a journalist clicks a node, the platform shall centre the view on that entity.
- **FR-4 — Performance:** WHEN the graph shows more than 50 connections, the platform shall render and pan without lag.
- **FR-5 — Timeline range:** WHEN the advanced graph view loads, the platform shall show a timeline slider spanning 2005–present with the current date highlighted.
- **FR-5 — Timeline filter:** WHEN a journalist moves the timeline slider, the platform shall update the visible connections to only those active during the selected period.
- **FR-5 — Selected date:** WHEN a journalist selects a period, the platform shall display the selected date as text near the slider.
- **FR-5 — Empty timeframe:** IF no connections are active during the selected timeframe, THEN the platform shall show "No connections found for this time period" with guidance to slide forward or backward or select a different year.
- **UX-DR1 — Pan/zoom:** WHEN connections exceed 10 on tablet or desktop, the platform shall support pan and zoom gestures, and clicking a node shall centre the view on that entity.
- **UX-DR3 — Timeline feedback:** WHEN the timeline slider changes the selected period, the platform shall provide clear visual feedback showing the selected period.
- **UX-DR4 — Mobile graph:** WHEN the viewport is below 768px, the platform shall show a touch-friendly graph where pinch zooms, single-finger drag pans, and tapping a node does not trigger accidental zoom.

## Invariants & Boundaries

- Binding invariants: `INV-1` (public information only)
- Must not change: the quick connection graph on the politician detail page (story 1.2); exports (story 2) and pathfinding (story 3) build on this view, they do not replace it.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| FR-4 (pan) | Drag on the exploration view | Graph pans in the drag direction | Live app UI check |
| FR-4 (zoom) | Wheel / pinch zoom | Zoom level displayed, clamped 25–400% | Live app UI check |
| FR-4 (centre) | Click a node | View centres on that entity | Live app UI check |
| FR-4 (performance) | More than 50 connections | Smooth pan without lag | Live app UI check — NOT VERIFIED on the 1.1 seed (11 connections); mechanics verified, scale not |
| FR-5 (timeline) | Move the slider | Visible connections change to the selected period; selected date shown | Live app UI check |
| FR-5 (empty) | Slider at a period with no connections | "No connections found for this time period" + guidance | Live app UI check |
| UX-DR4 (mobile) | Viewport below 768px | Pinch zoom and drag pan work; node taps do not zoom | Live app UI check at mobile viewport |

Verify: with the seed from story 1.1 loaded, open the exploration view for a seeded politician: drag and zoom to confirm pan/zoom and the zoom indicator; move the timeline slider to a period before the earliest donation and confirm the empty state; shrink the viewport below 768px and confirm pinch/drag behaviour.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-journalist-investigation-toolkit/epic-journalist-investigation-toolkit.md, section Requirements
- ux criteria — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Stories 2.1–2.2 Given/When/Then

## Notes

- Assumption: the seed's only dated relationships are donations (donation date); undated edges such as party affiliation remain visible when the timeline moves, since they are current, not historical. Confirm during build; if wrong, dated-only filtering is a one-line change.
- Risk reason (high): the riskiest path in Epic 2 — a multi-node graph plus timeline on real seeded data; a wrong date filter or pan/zoom breaks the whole investigation view.
