# Artifact spec: cohort-api

**DRAFT for Dan to correct.** Written by Claude from the planning notes (`build-plan/research/java-plan-2026-12-26.md`, `java-status-2026-12-26.md`), not from Dan's own words. Every guess is marked `[ask: ...]`. Anything taken from memory or an unverified source is marked **verify**. Template: `ai-era-job-kit/templates/artifact-spec.md` (read, not edited).

## One line
A Spring Boot service that serves a public synthetic patient cohort as read-only FHIR R4 and answers payer eligibility checks, built on the Java healthcare stack (HAPI FHIR, Spring). [ask: is this the five-second line you would say to a hiring manager?]

## Market skills it proves
[ask: the kit says to take these from `resume-score.json`; I did not run the scorer. Guess below, from the planning notes only.]
- Java (modern: 25 LTS, records, virtual threads possible later) and Spring Boot 4. **verify** against the scorer's top skills.
- HAPI FHIR and FHIR R4 (healthcare interoperability).
- REST API design, OpenAPI, idempotency.
- Maven, JUnit 5, CI/CD (GitHub Actions).
- Containers, Kubernetes and observability come from J3 (OpenTelemetry, Actuator probes), later.
- AI/MCP tools: the later Java MCP server (J1-10). [ask: still wanted?]

## Problem and users
- Who has the problem: developers of healthcare software who need realistic but harmless FHIR data and a payer to call, and Dan's own other projects (Coverage Check, fhir-over-mcp). [ask: who else?]
- What they do today: use a HAPI public test server (shared, mutable) or generate Synthea data by hand, or call a mock payer that is built into one project.
- Why it matters: a stable, versioned, read-only service means other projects test against the same bytes. [ask: your own words for why this matters.]

## Scope
- Must have (draft, mirrors `docs/spec.md` slices):
  - Loads the pinned synthetic cohort and refuses to start if it does not match its manifest.
  - Read and search `Patient` and the clinical resources by patient, as FHIR R4, with a correct capability statement and `OperationOutcome` errors.
  - `POST /eligibility` from `members.json`, matching Coverage Check's mock-payer protocol (plain answerer).
  - Gate green with no Docker; CI required check; ADRs.
- Nice to have: Actuator probes and OpenTelemetry (J1-8); container image built without a Docker daemon; Testcontainers CI job (J1-9, ADR 0007); Java MCP server (J1-10); Kubernetes (J3).
- Non-goals (on purpose): writes; real PHI of any kind; a failure-injecting payer (Coverage Check's mock payer does that); authentication beyond what a public demo needs [ask: public hosted demo or code only?]; a database (ADR 0006); the HAPI JPA server.

## Success metric
[ask: not in the notes.] Proposed: a clean clone passes `./mvnw -B -ntp verify` with no Docker in the runner's 1800 MB container; Coverage Check can point at `/eligibility` and pass its own contract table; every endpoint has a test that fails on a changed byte of data.

## Constraints
- Time: no timelines (planning rule); a backlog of slices. [ask: any date that matters?]
- Budget: none; free GitHub Actions only. No cloud account until J3, and not before a budget alarm. [ask: AWS credits unverified in the notes.]
- Data: synthetic only, no employer data. Source is `djwirz/synthetic-cohort`, tags `v0.1.0` to `v0.3.0`.
- Compliance: none beyond "no real data".
- Hosting: none planned for J1; J3 decides.
- Runner limits: no Docker, 1800 MB, 30 minutes, cold Maven cache.

## Quality plan
- Tests: unit and slice tests (JUnit 5, Spring's test support); a contract test table for `/eligibility`; tamper tests with a fixture. Integration (Docker) only if ADR 0007 option 2.
- Evals: none (no model in J1 until the MCP server).
- Observability: Actuator health, structured logs, OpenTelemetry off by default (J1-8).
- Accessibility and performance targets: n/a (API). [ask: any latency target?]
- Security basics: no secrets anywhere (gate needs none); gitleaks in CI; input validation on every endpoint; instruction text in the data treated as data and never interpreted.
- CI/CD: on every PR, `CI required` = secret scan + `./mvnw -B -ntp verify`. No deploy in J1.

## Depth target
Current rung: 0 (nothing built) · Target rung: 3 (engineered). [ask: 4 (used) if Coverage Check adopts it as its payer?]

## Build stack (in order)
1. Planning PR #1 (this one): spec, ADRs, CLAUDE.md, CI skeleton.
2. J1-2: HAPI-on-Boot spike and gate proof in the runner image.
3. J1-3 to J1-7: fetch and verify the cohort, Patient reads, clinical resources, startup check, eligibility.
4. J1-8: observability and container. Then J3 (Kubernetes) and J1-10 (MCP), by Dan's call.
