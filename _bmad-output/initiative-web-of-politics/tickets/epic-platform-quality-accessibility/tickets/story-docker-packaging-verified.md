---
tracker_id: ""
id: 8
type: story
title: "Backend and frontend Docker images build and run independently"
parent: "epic-platform-quality-accessibility"
covers: ["NFR-10", "NFR-11", "NFR-12", "NFR-13"]
okrs: []
invariants: []
context: ["docker-compose.yml", "docker/Dockerfile.backend", "docker/Dockerfile.frontend", "docker/nginx.conf", "backend-java/graph-core/pom.xml", "frontend/package.json"]
after: ["epic-citizen-explorer-foundation"]
assignee: ""
refined: true
hitl: false
risk: low
size: small
---

# Backend and frontend Docker images build and run independently

## Description

The separation the architecture promises — backend and frontend as distinct services
with their own builds and images — mostly exists already: two Dockerfiles, an nginx
config, and a compose file. This story verifies it end to end and closes the gaps:
both images build from a clean checkout, compose starts each service independently,
each can be stopped alone, and a broken image build fails loudly naming the service.

## Requirements

- **NFR-10 — Architecture:** WHEN the project builds, the backend and frontend shall build as separate services, each with its own directory structure.
- **NFR-11 — Build system:** WHEN the backend builds, it shall use its own Spring Boot build file (`backend-java/graph-core/pom.xml`).
- **NFR-12 — Build isolation:** WHEN the frontend builds, it shall build separately in its own directory with its own tooling (`frontend/package.json`).
- **NFR-13 — Docker images:** WHEN release images are built, the platform shall produce a separate backend image and a separate frontend image.
- **Failure — Broken image:** IF an image fails to build, THEN the build shall fail loudly naming the failing service rather than producing a partial stack.

## Invariants & Boundaries

- Binding invariants: none beyond the epic's
- Must not change: service behavior — this story verifies packaging only.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| NFR-13 images | build from clean checkout | two images produced, one per service | Live build check |
| NFR-10 independent run | docker compose up | backend and frontend start independently; either stops alone | Live compose check |
| NFR-11 / NFR-12 | inspect builds | Maven build and npm build run in their own directories | Live build check |
| Failure — broken | introduce a deliberate build break in one service | build fails naming that service; revert after | Live build check, then revert |

Verify: from a clean checkout, both images build; `docker compose up` starts both
services and either can be stopped alone without taking the other down; a deliberate
break in the frontend build fails naming the frontend.

## References

- parent — _bmad-output/initiative-web-of-politics/tickets/epic-platform-quality-accessibility/epic-platform-quality-accessibility.md, section Requirements
- epic-map — _bmad-output/initiative-web-of-politics/planning-artifacts/epics.md, Story 6.8 Given/When/Then

## Notes

- Risk rationale: low — verification of existing packaging; the main risk is assuming it works without running it.
