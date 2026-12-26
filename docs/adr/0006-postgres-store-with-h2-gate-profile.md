# ADR-0006: PostgreSQL store, with an in-process H2 profile for the unattended gate

- Status: accepted (Dan, 2026-12-26)
- Date: 2026-12-26

## Context
The cohort is a few dozen synthetic patients, read-only, loaded from a checksummed asset (ADR-0005). The night-shift runner has **no Docker**, so its gate cannot start Postgres. Dan wants Postgres anyway: it is the more real-world choice and a better portfolio piece. (J2, the third Holdfast, is also Postgres; the two stay independent.)

## Options considered
1. **In-memory maps.** Nothing to run; no database skill shown. (Was the earlier proposal.)
2. **PostgreSQL everywhere, Testcontainers in the gate.** Breaks the gate in the runner. Rejected.
3. **PostgreSQL as the real store, with an in-process H2 profile for the gate.** The gate and the runner need no Docker; Postgres runs in CI and in docker compose.
4. **H2 only.** No real Postgres anywhere; defeats the point.

## Decision
**Option 3.**
- Production and local demo: PostgreSQL, started by `docker compose` (compose file is a later slice; the app itself needs no Docker).
- `./mvnw -B -ntp verify` (the gate) runs with Spring profile `h2`: in-process H2, no network, no Docker, no secrets.
- A separate CI job runs the integration tests against real PostgreSQL through Testcontainers (ADR-0007), under Maven profile `integration`, and is in `CI required`'s `needs:`.
- Schema by Flyway migrations written in SQL that works on both; anything Postgres-only (types, functions) is kept out of the shared migrations or put behind a profile-specific migration folder, and the integration job is what proves it.
- The loader reads the verified bundles and fills the tables at startup (or on an explicit import command; J1-4 decides and says so).

## Why
It meets Dan's goal (Postgres) without making the unattended gate depend on Docker.

## Consequences
- **Known weakness, named:** H2 is not Postgres. A query can pass the gate and fail on Postgres. The `integration` CI job is the only thing that catches it, and the night-shift runner sees that only as red CI after the PR (one re-run). Keep H2-vs-Postgres differences few: plain SQL, no vendor features in the shared path.
- More moving parts than in-memory: migrations, a data-access layer, a loader, compose. The slice plan grows by about two slices (J1-4 store and loader, J1-12 compose).
- Startup time and memory still fit `-Xmx768m` for 23 MB of data; J1-2 and the store slice record it in words.
- No write endpoints. The capability statement says read-only.
