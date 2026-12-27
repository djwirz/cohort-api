# ADR-0007: Testcontainers, CI-only

- Status: accepted (Dan, 2026-12-26)
- Date: 2026-12-26

## Context
The night-shift runner gives its containers **no Docker socket and no privileged mode**, so Testcontainers cannot run in its gate. GitHub's `ubuntu-latest` runner has Docker. With Postgres as the store (ADR-0006) there is now a real thing to put in a container.

## Options considered
1. **No Testcontainers.** Postgres only in compose; nothing proves the SQL on a real database in CI.
2. **Testcontainers in a separate Maven profile (`integration`), run by its own CI job.** Visible skill; proves Postgres in CI.
3. **Testcontainers in default `verify`.** Breaks the runner's gate. Rejected.

## Decision
**Option 2**, "whatever works": the intent is good pieces, not speed. The gate (`./mvnw -B -ntp verify`) never needs Docker; `./mvnw -B -ntp verify -Pintegration` is the CI-only job, joined to `CI required`'s `needs:`.

## Why
It keeps the unattended gate Docker-free and still tests against real PostgreSQL where Docker exists.

## Consequences
- The CI job is a workflow edit, so **Dan** adds it (slice J1-9). Until then the H2 profile is the only database test, and the gap is named in ADR-0006.
- Integration slices should be few and small: the runner learns of a broken integration test only from red CI.
- Testcontainers on a native image (J3) is unconfirmed; not planned here.
