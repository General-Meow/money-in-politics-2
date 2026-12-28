# Session checkpoint — resume here

> Checkpoint saved 2026-12-28 (late). **Safe to delete after the next session resumes.**
> Branch: `master` · HEAD: `117aeef` · working tree: clean

## Where we are

**Story 1.1 of the Web of Politics initiative is BUILT, verified, and committed** on `master`
(commit `117aeef`, 49 files, prod +5435/−365 | tests +566/−0). Ticket 1.1 is marked
`built` via the ticket CLI. Full evidence and AC proof:

`_bmad-output/initiative-web-of-politics/tickets/epic-citizen-explorer-foundation/tickets/story-seed-search-and-donations-result.md`

What the story delivered (all verified live, not just unit-tested):

- **Seed pipeline**: real MPs from the parliament.uk Members API + real donations from the
  Electoral Commission register → Neo4j, with source attribution and fetch date per record.
  MERGE-idempotent (restart re-seeded 313 → 313 donations, zero duplicates). Seed window is
  the 60 most-recent donations per recipient (`app.seed.donations-per-recipient`) because the
  EC CSV endpoint ignores row-limit parameters (INV-2 etiquette).
- **API**: search (`/api/politicians/search?query=`), detail (`/api/politicians/{id}`),
  paginated donations (`/api/politicians/{id}/donations?page&size`, 10–20 clamped),
  dependency-free `/health`. Donation overviews union direct and party-affiliated paths.
- **UI**: search result cards with disambiguation + real empty state; detail page with
  FR-2 summary (total, unique donors, date range), top donors with entity-type badges,
  View All with 15/page pagination, source note with real fetch date; mobile layout
  (summary above tappable donor cards, 44px targets).
- **Docker**: `docker-compose.yml` rewritten and actually runnable —
  `docker compose up --build` serves the app on http://localhost:3000 with real seeded data
  (nginx proxies `/api`; Neo4j health-gates the backend).

Verification at close: 24/24 backend tests green (incl. 5 Testcontainers tests against real
Neo4j 5.20), `npm run build` clean, 16/16 Playwright live UI checks (desktop + 375px mobile),
screenshots in `.../tickets/epic-citizen-explorer-foundation/evidence/story-1.1/`.

## BLOCKER for tomorrow: pushing to origin will fail until auth is fixed

`git push` to `origin` (git@github.com:General-Meow/money-in-politics-2.git) currently fails:
**"Permission denied (publickey)"**. Diagnosed 2026-12-28:

- `~/.ssh/id_rsa` exists (RSA-4096, comment "github meow",
  fingerprint `SHA256:y9VrPSZgJXykwrt06xUaDJc/EngbJPbZQ0CsfuRlC6g`) and IS offered to
  GitHub, but GitHub rejects it → the key is not registered on the account (or was removed).
- No `gh` CLI installed; no `~/.git-credentials` (credential.helper=store but the file is
  absent); ssh-agent not running.

**Fix options (pick one, ~2 minutes):**

1. Add the existing public key to GitHub: copy `~/.ssh/id_rsa.pub` into
   https://github.com/settings/keys (as the General-Meow account), then verify with
   `ssh -T git@github.com` (expect "Hi General-Meow!").
2. Or generate a fresh key (`ssh-keygen -t ed25519 -C "github meow"`) and add it the same way.
3. Or switch to HTTPS + a personal access token:
   `git remote set-url origin https://github.com/General-Meow/money-in-politics-2.git`
   and let the credential prompt store it.

## Next steps on resume (in order)

1. Fix GitHub auth (above), confirm with `ssh -T git@github.com`.
2. Push: `git push -u origin master` (first push of this branch; nothing has been pushed yet).
3. If the compose stack is still running from today (`docker compose ps`), either keep it for
   a demo or stop it: `docker compose down`. Wipe seeded data with `docker compose down -v`.
4. Pick the next ticket from Epic 1 (see
   `_bmad-output/initiative-web-of-politics/tickets/epic-citizen-explorer-foundation/tickets/`)
   and re-enter the dev agent (BUILD route):
   `uv run --no-cache "_bmad/scripts/render_skill.py" --project-root . --skill .agents/skills/bmad-agent-dev --require-version 2`

## Key commands

- Full backend test suite (needs Docker; Testcontainers):
  `cd backend-java/graph-core && DOCKER_HOST=unix:///var/run/docker.sock mvn test`
  - **Environment note:** Testcontainers on this machine requires `api.version=1.40` in
    `~/.docker-java.properties` (Docker Engine 29 rejects docker-java's default 1.32).
    The file is already set up here.
- Frontend build: `cd frontend && npm run build` (node_modules installed; package-lock committed).
- Run the whole app: `docker compose up --build` → http://localhost:3000
  (backend logs the seed run: `docker compose logs backend`).
- Ticket-tree status:
  `uv run "_bmad/method/scripts/tickets.py" --project-root . status`

## Decisions recorded in the story result file (don't relitigate without reason)

- Seed sources: EC donations register + parliament.uk Members API (official only, INV-2).
- Donations modelled donor → recipient (party or politician); party donations surface on
  affiliated MPs' overviews via AFFILIATED_WITH.
- Seed window capped at 60 most-recent donations per recipient (EC endpoint has no working
  row limit; whole-register fetches would breach etiquette). Widen via config, no code change.
- SNP registered name is "Scottish National Party (SNP)" (exact-name filter needs it).
- Worked directly on `master` by Paul's instruction; no feature branches for this story.
- Downstream interfaces noted in the result file: donor links `/entity/<type lowercase>/<id>`
  (Epic 4 to implement), donations API shape, `/health` contract.