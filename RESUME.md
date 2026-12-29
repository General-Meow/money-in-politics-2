# Session checkpoint — resume here

> Checkpoint saved 2026-12-29 (Story 3.2 close — **Epic 3 complete**). **Safe to delete after the next session resumes.**
> Branch: `master` · HEAD: `a2297e7` · working tree: clean · Docker stack: UP

## Where we are

**Epics 1 and 2 are `done`; Epic 3 is fully BUILT (3.1, 3.2, 3.3).**

- **3.1** voting records + topic filter (`78631d8`) — evidence: `tickets/epic-voting-analysis-influence-scoring/tickets/story-voting-records-and-topic-filter-result.md`
- **3.2** donor alignment + vote comparison (`a2297e7`) — evidence: `…/story-donor-alignment-and-comparison-result.md`. Built TDD-first per the new team rule. John's amended proxy rulings are implemented and live-proven (SNP/Flynn: 100/100 divisions excluded rather than padded; bloc/outlier flags live: Rayner↔Starmer 100%, Flynn 63.6% outlier).
- **3.3** influence scores + rankings (`db973a1`) — evidence: `…/story-influence-scores-and-rankings-result.md`

Epic 3 stories all `built`; mark the **epic** file `done` only via Paul/orchestrator (edit
`tickets/epic-voting-analysis-influence-scoring/epic-voting-analysis-influence-scoring.md`
frontmatter `status:` directly — `tickets.py mark` never resolves container epics).

Remaining refined work: **`story-checkstyle-cleanup`** (Epic 6, `epic-platform-quality-accessibility/`) —
owns the pom gate binding + the ~3,100 existing violations; unblocked, good next build.
Epics 4–5 (`entity-detail-pages`, `community-engagement`) still `refined: false`.

## Next steps on resume (in order)

1. Paul pushes `db973a1`..`a2297e7` by hand.
2. Optional: mark Epic 3 epic-file `done` (Paul/orchestrator call).
3. Next build candidate: `story-checkstyle-cleanup` (re-enter BUILD route:
   `uv run --no-cache "_bmad/scripts/render_skill.py" --project-root . --skill .agents/skills/bmad-agent-dev --require-version 2`).
4. Stack is UP; after any backend rebuild: `docker compose up --build -d backend` →
   watch `docker compose logs backend` for "Seed complete" (~60 s hitting live EC + Commons Votes APIs).

## Key commands

- Backend tests (Testcontainers needs the Docker socket):
  `cd backend-java/graph-core && DOCKER_HOST=unix:///var/run/docker.sock mvn test`
  - Testcontainers on this machine needs `api.version=1.40` in `~/.docker-java.properties`
    (already set up).
- Frontend: `cd frontend && npm run build` — **`npm run lint` is broken repo-wide** (script
  exists, eslint not installed); the build is the real check.
- Ticket tree: `uv run "_bmad/method/scripts/tickets.py" --project-root . <status|next|trace|mark|note> [ref]`
  (positional folder/ref args, no `--folder`). `mark <ref> built` works; `note` is rejected once
  a result file exists — put downstream interface notes in the result file instead.
  Marking an **epic** `done` means editing the epic file's frontmatter `status:` directly —
  `tickets.py mark` only resolves tickets, never container epics.
- Memlog (Sofia's append-only log):
  `python3 .agents/skills/bmad-agent-po/scripts/memlog.py append --path _bmad-output/initiative-web-of-politics/.memlog.md --type event --text "…"`
- Playwright live checks live in `/tmp/pwcheck` (`voting-check.mjs`, `influence-check.mjs`,
  `alignment-compare-check.mjs`).
  **/tmp is wiped on reboot** — if gone: `mkdir /tmp/pwcheck && cd /tmp/pwcheck && npm install playwright &&
  npx playwright install chromium`, then rewrite the check script.
- Checkstyle (team rule `java-style-checkstyle`): `mvn -f backend-java/graph-core/pom.xml checkstyle:check`
  covers main sources only; for test sources use the Checkstyle 9.3 CLI with the plugin's
  google_checks.xml (extract: `unzip -p ~/.m2/repository/com/puppycrawl/tools/checkstyle/9.3/checkstyle-9.3.jar
  google_checks.xml > /tmp/google_checks.xml`). The pom's Spotless GJF 1.16 refuses JVM 25 —
  format with standalone google-java-format 1.28 (jar at /tmp/gjf.jar after reboot) until the
  checkstyle-cleanup story bumps it.

## Environment gotchas (verified, don't rediscover)

- The app uses **HashRouter** — live routes are `http://localhost:3000/#/politician/mp-4356`,
  `/#/graph/explore`, etc.
- Unknown-politician endpoints return **HTTP 403 live** (Spring Security) while the service
  throws 404 (unit-tested). Known pre-existing behaviour.
- Neo4j driver 5.16: `Value` has **no `asInstant()`** — the donation-overview pattern is
  `toString(max(...))` in Cypher + `LocalDate.parse(iso.substring(0,10))` in Java; mirror it.
- Variable-length Cypher must be `[r*1..N]`, not `[r*1.N]`. `types.Node` has no `hasLabels`.
- Playwright selector gotcha: `.explore-svg g` matches nested groups (strict-mode violation) —
  use `.explore-svg > g`.
- Same-document hash navigation: `waitForSelector` on an already-present element resolves
  against the STALE DOM — wait for the changed heading text instead (this bit the 3.1 check).
- Seeded MP ids: `mp-4356` Rayner, `mp-5099` Fahnbulleh, `mp-5316` Reader, `mp-4514` Starmer,
  `mp-4735` Flynn, `mp-420` Cooper, `mp-4504` Streeting; ~313 donations; 100 votes each; no
  `FAMILY_TIE` edges; no pre-2025 donation history.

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
- Team rules (`_bmad/custom/rules.toml`, committed in `54e4d1e`): `story-tdd` — tests first on
  every story (3.2 followed it); `java-style-checkstyle` — every touched/created Java file must
  be checkstyle-clean (google_checks.xml; GJF 1.28 at /tmp/gjf.jar after reboot — the pom's
  Spotless GJF 1.16 refuses JVM 25 until the cleanup story bumps it).
- Open question (all epics): `epics.md` defines no OKRs, so `Done when` checks bind to nothing;
  measured targets would need John (`bmad-agent-pm`) in a fresh chat.
- Donation/seed model, 60-donation window, SNP exact name, party-donation surfacing: see
  git history of the Epic 1 result files.
