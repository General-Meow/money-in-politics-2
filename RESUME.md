# Session checkpoint — resume here

> Checkpoint saved 2026-12-28 (end of day). **Safe to delete after the next session resumes.**
> Branch: `master` · HEAD: `78631d8` · working tree: clean · Docker stack: stopped (`docker compose down`)

## Where we are

**Epics 1 and 2 are `done`. Epic 3 is refined into three stories, and Story 3.1 is BUILT,
verified, reviewed and committed** (`78631d8`, 20 files, prod +949 | tests +325). Ticket 3.1 is
marked `built`. Full evidence and AC proof:

`_bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/tickets/story-voting-records-and-topic-filter-result.md`

What Story 3.1 delivered (all verified live on the seeded Docker stack, not just unit tests):

- **Real voting seed**: `CommonsVotesClient` pulls each MP's divisions from the Commons Votes
  API (`https://commonsvotes-api.parliament.uk/data/divisions.json/membervoting`, Open Parliament
  Licence). The API caps a page at 25, so history is paged with `skip` — 100 most-recent votes
  per MP (`app.seed.max-votes-per-mp`); 700 votes seeded live. `VoteTopics` classifies division
  titles into the seven source topics + "Other" (space-padded short keywords: " private" never
  matches a "vat" rule). Votes store as `(:Vote)-[:VOTED_IN]` with `outcome` resolved
  AYE/NO/ABSENT from the API's two booleans, plus `source`/`fetchedAt` (INV-2). MERGE-idempotent.
- **API**: `GET /api/voting/records/{politicianId}` → `VotingRecordResponse {records[], topics[],
  total, dataFetchedAt}`, 404 for unknown ids. The conflicting `@CrossOrigin("*")` is gone
  (global credentials CORS must not be overridden — same fix as Graph/Politician controllers).
- **UI**: `VotingRecordSection` on the politician detail page — lazy-open "View Voting Record"
  button, table (bill/division, topic pill, ✓/✗/⊘ + label, date), topic dropdown filter,
  "Absent from X of Y votes on this topic" line, empty state, source note with fetch date;
  mobile: sticky header over a vertically scrolling table (UX-DR4). Keyed by politician id so it
  remounts fresh on navigation (fixed a stale open-state/stale-data bug found in the live check).
- **Verification at close**: `mvn test` 47/47 (was 36), `npm run build` clean, Playwright live
  16/16 — including route-intercepted fixtures for the absence line and empty state (the live
  seed has no absences in 300 recent votes per MP, and every MP has votes). Medium review via the
  inline two-pass fallback (no reviewer subagent in this harness): clean, zero findings.

Epic 3 stories (all `refined: true`, in
`_bmad-output/initiative-web-of-politics/tickets/epic-voting-analysis-influence-scoring/`):

| Ref | Story | Status |
| --- | --- | --- |
| 3.1 | Citizens see how an MP votes, filterable by issue (FR-9, UX-DR4) | **built** |
| 3.2 | Citizens compare votes and see donor alignment (FR-10, FR-21, FR-9, UX-DR4) | backlog — **one open question, see below** |
| 3.3 | Researchers rank politicians by influence scores (FR-13, UX-DR4) | backlog — no open questions |

Epics 4–6 (`epic-entity-detail-pages-relationship-timeline`, `epic-community-engagement-system`,
`epic-platform-quality-accessibility`) are still `refined: false` with no tickets.

## OPEN QUESTION blocking Story 3.2's alignment metric

The source ACs (epics.md Story 3.2) assume donors hold a recorded position on each vote; public
data does not record that. Story 3.2 as written uses a computable proxy, recorded as an
**Assumption** in its ticket: a donor's position on a division = the majority outcome of that
donor's attributed party's seeded MPs in that division; unattributed donors are excluded from the
percentage and listed as "no recorded position". **Paul must confirm this (or send it to John,
`bmad-agent-pm`, in a fresh chat) before 3.2 is built.** The comparison half (FR-21) does not
depend on it. Story 3.3 has no open questions and can be built first if preferred.

## Next steps on resume (in order)

1. Push the two unpushed commits (Paul pushes by hand): `98e211d` (Refine Epic 3),
   `78631d8` (Story 3.1). GitHub auth was fixed earlier in the day; confirm with
   `ssh -T git@github.com` if anything looks odd.
2. Settle the Story 3.2 donor-position question (above), then pick 3.2 or 3.3.
3. Re-enter the dev agent BUILD route:
   `uv run --no-cache "_bmad/scripts/render_skill.py" --project-root . --skill .agents/skills/bmad-agent-dev --require-version 2`
4. Bring the stack up: `docker compose up --build -d` → http://localhost:3000. The backend
   re-runs the seed on every start (idempotent, ~40–60 s hitting the live EC + Commons Votes
   APIs); watch `docker compose logs backend` for "Seed complete". Neo4j data persists in the
   volume across `down`/`up`.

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
- Playwright live checks live in `/tmp/pwcheck` (`node voting-check.mjs` etc.). **/tmp is wiped
  on reboot** — if gone: `mkdir /tmp/pwcheck && cd /tmp/pwcheck && npm install playwright &&
  npx playwright install chromium`, then rewrite the check script.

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
- Open question (all epics): `epics.md` defines no OKRs, so `Done when` checks bind to nothing;
  measured targets would need John (`bmad-agent-pm`) in a fresh chat.
- Donation/seed model, 60-donation window, SNP exact name, party-donation surfacing: see
  git history of the Epic 1 result files.
