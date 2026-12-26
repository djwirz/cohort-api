# ADR-0006: In-memory store, no database

- Status: proposed
- Date: 2026-12-26

## Context
The cohort is a few dozen synthetic patients, read-only, loaded from a pinned asset. The service answers `Patient` and related reads, FHIR search by `patient`, and a payer eligibility lookup. J2 (the third Holdfast) is the Postgres project; J1 does not have to repeat it.

## Options considered
1. **In-memory maps built at startup** from the verified bundles. Nothing to run, the whole gate works with no Docker, and every slice is safe unattended.
2. **Embedded H2 or HSQL.** SQL skills on show, but nothing here needs queries; HAPI's JPA server brings Hibernate and a far larger surface for no user-visible gain.
3. **PostgreSQL** (Testcontainers in CI, Docker Compose locally). Real database skills, but it forces the CI-only integration job (ADR-0007), makes most correctness tests unrunnable by night-shift, and stores data that already has a source of truth.

## Decision
Option 1. Postgres appears in J2, not here.

## Why
A read-only dataset that is rebuilt from a checksummed asset every start has no durability problem to solve. The restriction the runner imposes (no Docker in the gate) is satisfied for free.

## Consequences
- Startup time grows with data size (23 MB of JSON now; fine). Memory is bounded by the 1800 MB container with `-Xmx768m`; J1-2 proves it.
- No write endpoints. The capability statement says read-only.
- If a later slice needs idempotency storage for eligibility (J1-7 asks for the same idempotency rules as the mock payer), keep it in a bounded in-memory map and say so; a persistent store would supersede this ADR.
