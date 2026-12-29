---
tracker_id: ""
id: 1
type: story
title: "Java sources pass Google checkstyle, enforced as a build gate"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-11"]
okrs: []
invariants: []
context: ["backend-java/graph-core/pom.xml", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/seed/SeedLoader.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/impl/GraphServiceImpl.java", "backend-java/graph-core/src/main/java/com/moneyinpolitics/webofpolitics/service/impl/VotingServiceImpl.java"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: medium
size: medium
---

# Java sources pass Google checkstyle, enforced as a build gate

## Description

The Java codebase carries 3,117 warning-severity violations of Google's checkstyle
rules (`google_checks.xml`) across 77 files — roughly 90% mechanical: indentation,
brace style, empty-line separators, import order. The team rule
(`_bmad/custom/rules.toml`, `java-style-checkstyle`) already requires any file a
change touches to be checkstyle-clean; existing violations are ignored for now and
must not break the build. This story does the full cleanup pass and turns the rule
into a hard gate: zero violations, checkstyle bound to the build, any violation
fails it.

## Requirements

- **Cleanup — zero violations:** WHEN the cleanup pass is complete THEN
  `mvn -f backend-java/graph-core/pom.xml checkstyle:check` with warning severity
  enforced (plugin configured with `<violationSeverity>warning</violationSeverity>`)
  reports 0 violations across all main Java sources.
- **Gate binding:** WHEN the cleanup lands THEN `checkstyle:check` shall be bound to
  the `validate` phase of the Maven lifecycle, so `mvn test` and `mvn verify` fail
  on any new violation.
- **No behavior change:** the pass shall be formatting and javadoc-only; no logic,
  API, or schema changes. The full backend test suite shall pass unchanged.
- **Remainder handled honestly:** violations that are not mechanically fixable
  (long string literals, javadoc summaries needing real content, star imports,
  multiple top-level classes) shall be fixed individually — not suppressed wholesale.
  Any `@SuppressWarnings`/suppression comment shall name the specific check and
  carry a reason.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| Cleanup zero violations | run checkstyle:check with warning severity | 0 violations, exit clean | `mvn checkstyle:check` output |
| Gate binding | run `mvn test` after introducing a deliberate violation in a scratch edit | build fails at validate with the violation named | Live build check, then revert |
| No behavior change | full backend test suite | all tests pass, same count as before | `mvn test` |
| Frontend unaffected | frontend build | unchanged and green | `npm run build` |

Verify: after the pass, `mvn -f backend-java/graph-core/pom.xml checkstyle:check`
reports 0 violations; `mvn test` is green; a deliberately introduced violation
fails `mvn validate` with the file and rule named.

## Notes

- Ruling (user, 2026-12-29): existing violations are ignored for now and shall not
  break the build; the incremental rule (a file edited by a change must be
  checkstyle-clean) is encoded in `_bmad/custom/rules.toml`. This ticket is the
  owner of the existing-violation backlog until it lands.
- Data snapshot at creation (2026-12-29): 3,117 violations / 77 files —
  IndentationCheck 1779, LeftCurlyCheck 350, RightCurlyAlone 350,
  EmptyLineSeparatorCheck 295, LineLengthCheck 94, CustomImportOrderCheck 91,
  SummaryJavadocCheck 72, NeedBracesCheck 30, rest small.
- Approach: an auto-format pass with the google-java-format engine clears ~2,800
  mechanically (via the existing `spotless:apply`, or standalone google-java-format
  — implementer's choice; Spotless is not the validator). The remainder (~120–150:
  line lengths, javadoc summaries, star imports, one-top-level-class) is manual.
- Scope: main sources only (the plugin's default — `includeTestSourceDirectory`
  stays false). Test sources stay covered by the incremental rule when touched.
- After landing: simplify the `java-style-checkstyle` fact in `_bmad/custom/rules.toml`
  — the "existing violations" clause becomes obsolete once the gate is real.
- Progress 2026-12-29 (story 4.1 session): SecurityConfig.java (was 14 violations) and SeedGraphRepository.java (was 108) brought to 0 violations as side-fixes in commits 661b40e and f43efc0; remaining scope is the other ~67 violating files. Current clean-file list available via target/checkstyle-result.xml after mvn checkstyle:check.
