# Artifact spec: cohort-api

Written by Claude from the planning notes, then corrected with Dan's answers of 2026-12-26 (marked *Dan*). What is still a guess stays marked `[ask: ...]`; anything from memory or an unverified source is marked **verify**. Template: `ai-era-job-kit/templates/artifact-spec.md` (read, not edited).

## One line
A Spring Boot service that serves a public synthetic patient cohort as read-only FHIR R4 and answers payer eligibility checks, built on the Java healthcare stack (HAPI FHIR, Spring). [ask: is this the five-second line you would say to a hiring manager?]

## Market skills it proves
[ask: the kit says to take these from `resume-score.json`; I did not run the scorer. Guess below, from the planning notes only.]
- Java 21 (LTS, records; virtual threads in J2) and Spring Boot 4.0. [ask: **verify** against the scorer's top skills; I did not run it.]
- HAPI FHIR and FHIR R4 (healthcare interoperability).
- REST API design, OpenAPI, idempotency.
- PostgreSQL, Flyway migrations, Testcontainers (CI).
- Maven, JUnit 5, CI/CD (GitHub Actions).
- Containers, Kubernetes and observability come from J3 (OpenTelemetry, Actuator probes), later.
- AI/MCP tools: the later Java MCP server (J1-10). [ask: still wanted?]

## Problem and users
- Who has the problem: developers of healthcare software who need realistic but harmless FHIR data and a payer to call, and Dan's own other projects (Coverage Check, fhir-over-mcp). Dan: it is mainly a way to poke at Java.
- What they do today: use a HAPI public test server (shared, mutable) or generate Synthea data by hand, or call a mock payer that is built into one project.
- Why it matters: a stable, versioned, read-only service means other projects test against the same bytes, and the project shows the Java healthcare stack as it is run in the field (older, supported-line versions on purpose).

## Scope
- Must have (draft, mirrors `docs/spec.md` slices):
  - Loads the pinned synthetic cohort and refuses to start if it does not match its manifest.
  - Read and search `Patient` and the clinical resources by patient, as FHIR R4, with a correct capability statement and `OperationOutcome` errors.
  - `POST /eligibility`: the payer eligibility check (X12 270/271 in the real world, FHIR `CoverageEligibilityRequest`/`Response`). A plain answerer over `members.json`, matching Coverage Check's mock-payer protocol.
  - Gate green with no Docker; CI required check; ADRs.
- Nice to have: Actuator probes and OpenTelemetry (J1-8); container image built without a Docker daemon; docker compose (J1-12); move to Boot 4.2 (J1-11); Java MCP server (J1-10); Kubernetes (J3).
- Non-goals (on purpose): writes; real PHI of any kind; a failure-injecting payer (Coverage Check's mock payer does that); a hosted demo unless free and easy (Dan); the HAPI JPA server.

## Success metric
*Dan:* success is relative; the point is to poke at Java. So it is qualitative: a runnable public service with tests, CI, ADRs and an honest case study. No numbers.

## Constraints
- Time: no timelines (planning rule); a backlog of slices.
- Budget: none; free GitHub Actions only. No cloud account until J3, and not before a budget alarm. [ask: AWS credits unverified in the notes.]
- Data: synthetic only, no employer data. Source is `djwirz/synthetic-cohort`, tags `v0.1.0` to `v0.3.0`.
- Compliance: none beyond "no real data".
- Hosting: none planned for J1; J3 decides.
- Runner limits: no Docker, 1800 MB, 30 minutes, cold Maven cache.

## Quality plan
- Tests: unit and slice tests (JUnit 5, Spring's test support) on an in-process H2 profile (the unattended gate, no Docker); a contract test table for `/eligibility`; tamper tests with a fixture; integration tests on real PostgreSQL with Testcontainers in a CI-only job (ADR 0006, 0007).
- Evals: none (no model in J1 until the MCP server).
- Observability: Actuator health, structured logs, OpenTelemetry off by default (J1-8).
- Accessibility and performance targets: n/a (API); no numeric targets.
- Security basics: no secrets anywhere (gate needs none); gitleaks in CI; input validation on every endpoint; instruction text in the data treated as data and never interpreted.
- CI/CD: on every PR, `CI required` = secret scan + `./mvnw -B -ntp verify`. No deploy in J1.

## Depth target
Current rung: 0 (nothing built) · Target rung: 3 (engineered). [ask: 4 (used) if Coverage Check adopts it as its payer?]

## Build stack (in order)
1. Planning PR #1 (this one): spec, ADRs, CLAUDE.md, CI skeleton.
2. J1-2: skeleton, wrapper and HAPI on Boot 4.0.x; gate proof in the runner image.
3. J1-3 to J1-7: fetch and verify the cohort, store and Patient reads, clinical resources, startup check, eligibility.
4. J1-8: observability and container. Then J3 (Kubernetes) and J1-10 (MCP), by Dan's call.
