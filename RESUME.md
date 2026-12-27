# Session checkpoint — resume here

> Temporary checkpoint saved when planning was paused. **Safe to delete after resuming.**
> Branch: `master` · exact timestamp: see `git log`

## What this project is

**The Web of Politics** — a UK political-finance network-visualization platform.
Planning is set up in BMad, the backend build is repaired, and the ticket tree is ready to populate.

## Done (committed)

- **Backend build is green.** `mvn clean package` succeeds and produces
  `backend-java/graph-core/target/web-of-politics-backend.jar` — the exact jar `docker/Dockerfile.backend` copies.
  - Fixed along the way: pom parent version pinned, pom moved into `graph-core/`, a nonexistent
    `org.neo4j:neo4j-jaxrs` dependency removed, 14 missing DTO types added, ~22 source fixes,
    and a `junit.version` property collision with the Spring Boot BOM resolved (test libs now let the BOM own versions).
- **Planning artifacts repaired.** `epics.md` (v1.2 · 6 epics · 34 stories) now lives at
  `_bmad-output/initiative-web-of-politics/planning-artifacts/epics.md`.
- **Initiative container created** at `_bmad-output/initiative-web-of-politics/initiative-web-of-politics.md`
  (frontmatter only — no tickets yet).
- **BMad v7 tooling installed** (`_bmad/method/scripts/`, `_bmad/scripts/`); 33 retired v6-era skill folders removed.

## Paused mid-task: the Sofia (Product Owner) handoff

We were slicing the initiative into the BMad ticket tree (initiative → epics → stories).
The epic-map draft was presented and is **waiting on your decisions below**.
No ticket files have been created yet — nothing is half-written.

## Decisions waiting on you

**1. Ordering — the data question.** The real government-data ingestion (story 6.4) and historical
loading (6.7) live in Epic 6, *last* in build order. Build Epic 1 first and citizens search an empty graph.

- **Sofia's pick:** keep Epic 1 first, but fold a thin "load a minimal seed of real politician + donor
  data" into its opening story, so the riskiest path (real UK data → graph → UI) is proven on day one.
  The rest of Epic 6 then weaves in as we go.
- **Alternative A:** strict 1→6 order, exactly as `epics.md` is written.
- **Alternative B:** pull a dedicated data-foundation epic to the front.

**2. Three flags** (to be recorded as open questions unless you object):

- **Coverage gaps:** FR17 (government ingestion), FR22 (donations from 2005), and FR19 (validation
  transparency) have no clean single owning epic.
- **Epic 6 is a grab bag:** 12 stories spanning real features, data foundation, and infra. Lean: adopt
  as-is now, split only if it bites during slicing.
- **No success measures:** `epics.md` defines no OKRs, so "Done when" checks have nothing to bind to yet.

## Next steps on resume

1. You pick the ordering option (and weigh in on the three flags).
2. Sofia adopts `epics.md` into the initiative container (verbatim FR/NFR/UX-DR IDs), creates the six
   epic folders + `tickets/tickets.toml`, runs the tree checks, and commits.
3. Refine Epic 1 and slice its stories; pick the first story to build.

## Key commands

- Build: `cd backend-java/graph-core && mvn clean package`
- Ticket-tree status: `export PATH="$HOME/.local/bin:$PATH" && uv run "_bmad/method/scripts/tickets.py" --project-root "." status`
- Re-enter Sofia (PO): `uv run --no-cache "_bmad/scripts/render_skill.py" --project-root "." --skill ".agents/skills/bmad-agent-po" --require-version 2`

## The epic map (draft — presented, not yet written to the tree)

| # | Epic | Stories | Owns |
|---|------|---------|------|
| 1 | Citizen Explorer Foundation | 4 | FR1–3 — search, donation overview, quick graph, type filters |
| 2 | Journalist Investigation Toolkit | 7 | FR4–8, 18, 20, 23 — advanced graph, timeline, exports, pathfinding |
| 3 | Voting Analysis & Influence Scoring | 4 | FR9, 10, 13, 21 — vote compare, donor alignment, influence scores |
| 4 | Entity Detail Pages & Relationship Timeline | 3 | FR11, 12 — entity profiles, relationship history |
| 5 | Community Engagement System | 4 | FR15, 16 — submissions + moderation |
| 6 | Platform Quality & Accessibility | 12 | FR14, NFR1–13 — performance, GDPR, ingestion, infra |