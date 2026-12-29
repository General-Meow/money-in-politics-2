# Session checkpoint — resume here

> Checkpoint saved 2026-12-29 (Story 4.1 close — **Epic 4 story 1 done**). **Safe to delete after the next session resumes.**
> Branch: `master` · HEAD: `1d7b5d9` · working tree: clean · Docker stack: UP

## Where we are

**Epics 1–2 `done`; Epic 3 stories built (epic file not yet marked); Epic 4 story 4.1 `done`.**

This session (on top of `9cdcfdf`, which refined epics 4–6 into sized stories):

- **4.1** entity detail page core (`e039c64`, marked `done` in `1d7b5d9`) — evidence:
  `tickets/epic-entity-detail-pages-relationship-timeline/tickets/story-entity-detail-page-core-result.md`
  (full verification table, rulings, review record). Backend `EntityServiceImpl` + profile API;
  frontend detail page with badge, connections summary, attribution, breadcrumbs, not-found
  state, mobile CSS; graph nodes + donor links navigate to it. Suite 93/93, checkstyle clean on
  touched files, live API proven (SABK LTD ↔ Wes Streeting, unknown → 404).
- **Platform fix** (`661b40e`): `/error` now permitted in `SecurityConfig` — backend error
  statuses (400/404) reach clients instead of being masked as 403 platform-wide. File also
  checkstyle-clean (was 14 violations).
- **Seed provenance** (`f43efc0`): `SeedGraphRepository` reformatted checkstyle-clean (was 108
  violations) and `upsertDonation` now writes `source`/`fetchedAt` on donor nodes (INV-2).
  Red→green proven via `SeedLoaderIntegrationTest`. Progress noted on the cleanup ticket (`65c7717`).

Epic 4 frontier (both refined, unassigned): **4.2 Connected Entities Deep Dive** (medium) and
**4.3 Relationship Timeline** (medium — `EntityService.getRelationshipTimeline` currently throws
`UnsupportedOperationException` by design; the story implements it). Note the story numbering in
`epics.md` (4.1/4.2/4.3) differs from the ticket tree's story order (1=detail core, 2=deep dive,
3=timeline) — the ticket tree is authoritative.

Remaining: **`story-checkstyle-cleanup`** (Epic 6) — 2 files resolved this session, ~67 violating
files remain, owns the pom gate binding. Epics 5–6 have refined stories; Epic 3 epic file still
needs a `done` mark (Paul/orchestrator edit frontmatter directly).

## Next steps on resume (in order)

1. Paul pushes `9cdcfdf`..`1d7b5d9` by hand.
2. Optional: mark Epic 3 epic file `done`; run the 4.1 UI live checks (see below).
3. Next build candidate: **4.2** (re-enter BUILD route:
   `uv run --no-cache "_bmad/scripts/render_skill.py" --project-root . --skill .agents/skills/bmad-agent-dev --require-version 2`).
   Stack is UP; after any backend rebuild: `docker compose up --build -d backend` →
   watch `docker compose logs backend` for "Seed complete" (~60 s hitting live EC + Commons Votes APIs).

## Key commands

- Backend tests (Testcontainers needs the Docker socket):
  `cd backend-java/graph-core && DOCKER_HOST=unix:///var/run/docker.sock mvn test`
  - Testcontainers on this machine needs `api.version=1.40` in `~/.docker-java.properties`
    (already set up).
- Frontend: `cd frontend && npm run build` — **`npm run lint` is broken repo-wide** (script
  exists, eslint not installed); the build is the real check.
- Ticket tree: `uv run "_bmad/method/scripts/tickets.py" --project-root . <status|next|trace|mark|note> [ref]`
  (positional folder/ref args, no `--folder`). `mark <ref> built`/`done` work; `note` is rejected once
  a result file exists — put downstream interface notes in the result file instead.
  Marking an **epic** `done` means editing the epic file's frontmatter `status:` directly —
  `tickets.py mark` only resolves tickets, never container epics.
  Result-file frontmatter `ticket:` must be the epic-local id (e.g. `1`), not the ref (`4.1`),
  or the CLI won't recognise the plan file.
- Memlog (Sofia's append-only log):
  `python3 .agents/skills/bmad-agent-po/scripts/memlog.py append --path _bmad-output/initiative-web-of-politics/.memlog.md --type event --text "…"`
- Playwright live checks live in `/tmp/pwcheck` (`voting-check.mjs`, `influence-check.mjs`,
  `alignment-compare-check.mjs`) — **it exists right now** (survived this session).
  **/tmp is wiped on reboot** — if gone: `mkdir /tmp/pwcheck && cd /tmp/pwcheck && npm install playwright &&
  npx playwright install chromium`, then rewrite the check script.
  Story 4.1's UI cases (graph-node click-through, breadcrumbs on arrival, 375px mobile) were
  recorded NOT VERIFIED (API + bundle evidence only) — a Playwright pass over
  `/#/entity/company/donor-ec-104887` would close them.
- Checkstyle (team rule `java-style-checkstyle`): `mvn -f backend-java/graph-core/pom.xml checkstyle:check`
  covers main sources only; for test sources use the Checkstyle 9.3 CLI with the plugin's
  google_checks.xml (extract: `unzip -p ~/.m2/repository/com/puppycrawl/tools/checkstyle/9.3/checkstyle-9.3.jar
  google_checks.xml > /tmp/google_checks.xml`). The pom's Spotless GJF 1.16 refuses JVM 25 —
  format with standalone google-java-format 1.28 (jar at /tmp/gjf.jar, present) until the
  checkstyle-cleanup story bumps it.
  Style that passes: 2-space indent, single lexicographic import block, javadoc summary + period
  on every public method, braces on all ifs, ≤100 cols, text-block content aligned with `"""`.
  `SecurityConfig.java` and `SeedGraphRepository.java` are now clean.

## Environment gotchas (verified, don't rediscover)

- The app uses **HashRouter** — live routes are `http://localhost:3000/#/politician/mp-4356`,
  `/#/entity/company/donor-ec-104887`, etc.
- ~~Unknown-politician endpoints return HTTP 403 live~~ — **FIXED this session** (`661b40e`,
  `/error` permitted); error statuses now reach clients. The controller-local
  `@ExceptionHandler` on `EntityDetailsController` stays as belt-and-braces.
- Neo4j driver 5.16: `Value` has **no `asInstant()`** (and no `asDateTime()` either — story 4.1
  hit both) — the working pattern is `toString(...)` in Cypher; mirror it.
- Variable-length Cypher must be `[r*1..N]`, not `[r*1.N]`. `types.Node` has no `hasLabels`.
- Playwright selector gotcha: `.explore-svg g` matches nested groups (strict-mode violation) —
  use `.explore-svg > g`.
- Same-document hash navigation: `waitForSelector` on an already-present element resolves
  against the STALE DOM — wait for the changed heading text instead (this bit the 3.1 check).
- Seeded MP ids: `mp-4356` Rayner, `mp-5099` Fahnbulleh, `mp-5316` Reader, `mp-4514` Starmer,
  `mp-4735` Flynn, `mp-420` Cooper, `mp-4504` Streeting; ~313 donations; 100 votes each; no
  `FAMILY_TIE` edges; no pre-2025 donation history. Entity ids: `donor-ec-<id>` /
  `donor-name-<slug>`, `party-<slug>` (e.g. `donor-ec-104887` SABK LTD, `party-labour-party`).

## Decisions recorded (don't relitigate without reason)

- Work directly on `master` by Paul's instruction; Paul pushes by hand.
- Epic 3 split into 3 chunky stories (approved); voting data seeded from the Commons Votes API
  in 3.1 (deprecated digiminster URLs not used); no ux-epic/arch-epic companions (personal
  stakes, consistent with Epics 1–2); builder follows epics.md Given/When/Then.
- Story 3.1 rulings (full list in its result file): 100-vote window paged 25 at a time;
  per-MP vote-fetch failure logged + skipped (voting is additive); `dataFetchedAt` as
  `LocalDate`; "Other" = 54% of recent votes accepted (seven topics are coarse — no keyword
  overfitting to this week's bills); section keyed by politician id.
- Parked for Epic 3: voting-comparison and rankings CSV exports (epic Boundaries exclude voting
  export); per-vote absence reasons (the API publishes none).
- Story 3.3 rulings (full list in its result file): concentration = top-5 donor share ×100;
  diversity = min(100, relTypes×20 + categories×10); insufficient = no donations OR no
  connections; diversity counts only the politician's own edges (party-path donations stay in
  the donation overview); rankings at `/#/influence`.
- Story 3.2 rulings (full list in its result file): donor attribution = the party they gave to
  (multi-party donors unattributed); overall % shared-vote-weighted; ABSENT-with-position counts
  as analysed but not shared; zero-shared topics omitted; backend accepts 1-MP compare (200),
  UI prompts. John's three amendments implemented + live-proven.
- Story 4.1 rulings (full list in its result file): `entityType` path segment informational
  (lookup keys on unique namespaced ids); attribution falls back to EC-register constant +
  donation provenance (superseded by `f43efc0` node-level provenance; fallback kept as
  defence); external-links live check deferred — no seed source provides websites (conditional
  requirement vacuously satisfied; plumbing shape-tested).
- Team rules (`_bmad/custom/rules.toml`, committed in `54e4d1e`): `story-tdd` — tests first on
  every story (4.1 followed it, incl. red→green for the seed provenance fix);
  `java-style-checkstyle` — every touched/created Java file must be checkstyle-clean
  (google_checks.xml; GJF 1.28 at /tmp/gjf.jar — the pom's Spotless GJF 1.16 refuses JVM 25
  until the cleanup story bumps it).
- Open question (all epics): `epics.md` defines no OKRs, so `Done when` checks bind to nothing;
  measured targets would need John (`bmad-agent-pm`) in a fresh chat.
- Donation/seed model, 60-donation window, SNP exact name, party-donation surfacing: see
  git history of the Epic 1 result files.