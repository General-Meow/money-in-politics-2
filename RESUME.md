# Session checkpoint — resume here

> Checkpoint saved 2026-12-29 (Story 3.3 close). **Safe to delete after the next session resumes.**
> Branch: `master` · HEAD: `db973a1` · working tree: has unrelated uncommitted changes (see below) · Docker stack: UP (backend + frontend + neo4j + postgres)

## Where we are

**Epic 3.1 and 3.3 are `built`.** Story 3.3 (influence scores, FR-13/UX-DR4) was built, verified
(mvn 60/60, Playwright live 21/21, frontend build clean), reviewed (medium, inline two-pass
fallback; 1 finding fixed), and committed (`db973a1`, 19 files — bulk of the diff is the Google
checkstyle reformat the new team rule requires on touched files). Full evidence:
`_bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/tickets/story-influence-scores-and-rankings-result.md`

Story 3.3 delivered: combined influence score (donor concentration = top-5 donor share ×100;
connection diversity = min(100, relTypes×20 + categories×10); combined = mean) for all seeded
MPs; `GET /api/voting/influence` + `/influence/{id}`; `/#/influence` leaderboard with expandable
breakdowns and the 4-band filter; detail-page widget with gauges, explanation, See Breakdown,
>80 alert badge, insufficient-data state, mobile compact card. Insufficient-data MPs rank last
with null scores.

| Ref | Story | Status |
| --- | --- | --- |
| 3.1 | Citizens see how an MP votes, filterable by issue (FR-9, UX-DR4) | **built** |
| 3.2 | Citizens compare votes and see donor alignment (FR-10, FR-21, FR-9, UX-DR4) | refined — **John's ruling applied in working tree (uncommitted), see below** |
| 3.3 | Researchers rank politicians by influence scores (FR-13, UX-DR4) | **built** |

Epics 4–6: `epic-platform-quality-accessibility` now has a refined ticket (`story-checkstyle-cleanup`);
`epic-entity-detail-pages-relationship-timeline` and `epic-community-engagement-system` still
`refined: false`.

## UNCOMMITTED changes in the working tree (not mine — do not sweep into the next commit blindly)

- `story-donor-alignment-and-comparison.md` — Story 3.2 ACs amended (strict-majority proxy refinement:
  *other* seeded MPs of the donor's party, ties/coverage exclusions, labelled "no recorded position").
  Looks like John's ruling landed; confirm with Paul before building 3.2.
- `_bmad/custom/rules.toml` — two new team rules: `story-tdd` (tests first, every story) and
  `java-style-checkstyle` (touched files must be checkstyle-clean, google_checks.xml).
- `backend-java/graph-core/pom.xml` — maven-checkstyle-plugin wired (owned by the checkstyle-cleanup story).
- `tickets/epic-platform-quality-accessibility/tickets/` — new checkstyle-cleanup story.
- `_bmad-output/initiative-web-of-politics/handoff-john-story-3.2-donor-position.md` — handoff brief I wrote.

## Next steps on resume (in order)

1. Paul pushes `db973a1` by hand (plus whatever he wants from the uncommitted set above).
2. Story 3.2 is the only remaining Epic 3 story: confirm John's amended ACs are the settled spec,
   then BUILD. Note the new `story-tdd` rule applies: write the failing unit tests first.
3. The checkstyle-cleanup story (Epic 6) is refined and unblocked — candidate next build;
   it owns the pom gate binding and the ~3,100 existing violations.
4. Stack is already UP; after any backend rebuild: `docker compose up --build -d backend` →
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
- Playwright live checks live in `/tmp/pwcheck` (`voting-check.mjs`, `influence-check.mjs`).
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
- Team rules (`_bmad/custom/rules.toml`, uncommitted): `story-tdd` — tests first on every story
  (3.3 predated the rule; noted as a deviation in its result file); `java-style-checkstyle` —
  every touched/created Java file must be checkstyle-clean (google_checks.xml).
- Story 3.2 proxy: John's amended ACs (strict majority of the donor's party's *other* seeded
  MPs; ties/coverage exclusions) sit uncommitted in the working tree — confirm before building.
- Open question (all epics): `epics.md` defines no OKRs, so `Done when` checks bind to nothing;
  measured targets would need John (`bmad-agent-pm`) in a fresh chat.
- Donation/seed model, 60-donation window, SNP exact name, party-donation surfacing: see
  git history of the Epic 1 result files.
