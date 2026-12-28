---
title: "Journalists export the graph and relationship lists for publication"
ticket: "2"
status: built
interactive: true
review: "medium"
baseline_revision: "c1c70e7e7fc7badf51eed7d91102016c8ab23652"
---

# Story 2.2 result — export for publication (JSON / GDV / CSV / package)

Built on `master` from baseline `c1c70e7`. Verified against the real running app
(Docker Compose stack + Playwright with real download capture and file
inspection), not just unit tests.

## What was built

- **`frontend/src/services/graphExport.ts` (new)** — pure export builders plus
  download helpers:
  - `buildSnapshotJson` — visible nodes/edges with **current-view positions**
    (zoom/pan applied) and metadata (export timestamp, timeline filter, zoom
    level, pan offset, counts).
  - `buildGdvDot` — Graphviz DOT with node styling by entity type, edge
    relationship labels, and layout coordinates.
  - `buildRelationshipsCsv` — source/target id, name, type, relationship type,
    start date, end-date column (register records no end date — column kept,
    empty).
  - `buildReadme` / `buildMetadataJson` — provenance statement and privacy
    notice (INV-1), timestamp/filters/zoom metadata.
  - `renderSvgToPng` — serialises the live SVG with inlined label styles to a
    2400×1200 PNG.
  - `buildPublicationPackage` — ZIP (JSZip) of PNG + JSON + CSV + README +
    metadata.
  - Timestamp-suffixed filenames per export; nothing is overwritten.
- **`ExploreGraph.tsx`** — Export panel: Export JSON, Export GDV, Download
  relationships (CSV), Export for Publication; "Preparing export…" status and
  an error path; buttons disabled while an export runs. Exports capture the
  live view state (visible edges after timeline filtering, zoom/pan, year).
- **`explore-graph.css`** — export panel styles; buttons ≥44px tall (UX-DR4).
- **`package.json`** — added `jszip@^3.10.2`.

**Ruling:** exports are generated client-side from the live view state rather
than via the backend `/api/graph/export/*` stubs — the export must capture the
current filters/zoom/pan, which only the browser knows; the stub endpoints stay
untouched for later stories. Cost if wrong: none — the downloaded artefacts are
identical either way for the seeded graph.

**Parked (epic Notes, not dropped):** journalist notes annotation, Export
History list, and >100-row background progress with a progress indicator.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| FR-6 JSON | `graphExport.ts` buildSnapshotJson | Playwright download + parse | PASS — 11 nodes/10 edges, metadata (timestamp, filter, zoom), positions numeric |
| FR-6 GDV | `graphExport.ts` buildGdvDot | Playwright download + inspect | PASS — `digraph`, node labels, edge labels, `pos="x,y!"` coordinates |
| FR-6 filter scope | visibleEdges passed to builders | Playwright: timeline 2020 → export | PASS — 0 edges, `filters.timelineYear: 2020` recorded |
| FR-6 filename | `exportFilename` | Playwright suggested filenames | PASS — `graph-mp-4356-<timestamp>.json/.gv` |
| FR-7 CSV | `graphExport.ts` buildRelationshipsCsv | Playwright download + parse | PASS — exact header, 10 rows, donation + party_affiliation (both directions) |
| FR-23 package | `buildPublicationPackage` | Playwright download + python zipfile | PASS — entries README.md/graph.json/graph.png/metadata.json/relationships.csv; PNG 2400×1200 (≥1200×600); README has Provenance + Privacy notice; metadata has timestamp/filters/zoom |
| FR-23 safety (INV-1) | `buildReadme` privacy notice + public data only | Package inspection + seed data | PASS — no private contact details in any artefact |
| UX-DR4 mobile | 44px buttons, client-side download on completion | Playwright 375px viewport | PASS — button height 44px |
| >100-row background progress | — | — | NOT VERIFIED — parked per epic Notes (seed max 37 nodes) |

Commands: `npm run build` → clean; Playwright `export-check.mjs` → **16/16**
passed with real downloads saved and inspected (`/tmp/pwcheck/dl/`); package
inspected with python `zipfile` (PNG magic + IHDR dimensions). `npm run lint`
unavailable — eslint is not installed in this repo (pre-existing; script
present, dependency absent). Backend untouched by this story; `mvn test` was
31/31 green at baseline and no backend files changed.

## Review

- Level: **medium** (unspecified → default). Reviewer target: none available in
  this harness — ran inline as a documented fallback (two passes over the diff
  since baseline, including the untracked `graphExport.ts`), not an independent
  reviewer.
- Verdict: clean, zero findings.
- Checked: builders' escaping (DOT/CSV), `downloadBlob` URL revocation after
  synchronous click, PNG letterboxing via default preserveAspectRatio (acceptable —
  graph centred), empty-export edge case (metadata nodeCount = 1), duplicate
  filenames within one second (browser appends `(1)`, no overwrite).
- Rejected findings: none.

## Changed files

`frontend/src/services/graphExport.ts` (new),
`frontend/src/components/ExploreGraph.tsx`,
`frontend/src/components/explore-graph.css`,
`frontend/package.json`, `frontend/package-lock.json`.
