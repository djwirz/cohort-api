# ADR-0007: Testcontainers, if used, runs only in a CI-only job

- Status: proposed (**Dan: wanted at all?**)
- Date: 2026-12-26

## Context
The night-shift runner gives its containers **no Docker socket and no privileged mode** and checks that in its own tests. So Testcontainers cannot run in the runner's gate. GitHub's `ubuntu-latest` runner has Docker. With an in-memory store (ADR-0006) there is no database to put in a container; the only thing a container test could do is boot the service image and call it.

## Options considered
1. **No Testcontainers.** Gate and CI are the same command. Nothing the runner cannot see.
2. **Testcontainers in a separate `integration` Maven profile**, run by its own CI job that joins `CI required`'s `needs:`. One small class that starts the built image and calls `/actuator/health` and `/fhir/metadata`. Visible skill; the runner learns of breakage only through red CI, with one re-run.
3. **Testcontainers in the default `verify`.** Breaks the gate in the runner. Rejected.

## Decision
Proposed: **option 1 for now**, with option 2 as the optional slice J1-9 if Dan wants the skill visible. Either way: the gate runs `./mvnw -B -ntp verify` with no Docker, and the `integration` profile is never part of it.

## Why
The runner cannot test what needs Docker, and nothing in this service needs a container to be tested correctly. Adding it only for show costs a workflow edit (Dan's) and one failure mode unattended sessions cannot see.

## Consequences
- If option 2 is chosen: the profile is `-Pintegration`, the CI job is added by Dan, and J1-9 is small and few.
- J3's kind-in-CI check (manifests, curl against a local cluster) is a different CI job and does not need Testcontainers.
- Revisit if the store becomes Postgres (supersedes ADR-0006).
