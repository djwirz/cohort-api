# cohort-api: spec

Status: **Draft for PR #1** · Date: 2026-12-26 · Owner: Dan · Source of the slice numbers: `build-plan/research/java-plan-2026-12-26.md` §3

ADRs 0002 to 0007 are **accepted** (Dan's answers, 2026-12-26; §7 records them). Stack: Java 21, Spring Boot 4.0.x, HAPI FHIR 9.0.1 server module, Maven wrapper, PostgreSQL with an in-process H2 profile for the unattended gate, Testcontainers in a CI-only job.

## 1. Problem and shape

Other projects (Coverage Check, fhir-over-mcp) use the synthetic cohort as Python data. A Java healthcare service needs the same data behind a FHIR API and a payer to ask about coverage. cohort-api serves the pinned, checksummed cohort **read-only** as FHIR R4 and answers payer eligibility checks from `members.json`. It is the first of three deliberate Java projects (J1; J2 is a third Holdfast, J3 is Java on Kubernetes), chosen to prove Spring, HAPI FHIR and modern Java on healthcare data, not to add features the Python repos already have.

Synthetic data only. No employer data, names or code.

## 2. Non-goals

- Writes of any kind. The capability statement says read-only.
- HAPI's JPA server (our own store behind HAPI resource providers; ADR 0003, 0006).
- A failure-injecting payer. `POST /eligibility` is a plain answerer (§3); Coverage Check's mock payer keeps fault injection, limits and failure profiles.
- A hosted demo, unless it is free and easy. Auth beyond what a public demo needs.
- Native-image builds in the gate (they do not fit 1800 MB); they are CI or by hand (J3).

## 3. Surface (draft)

| Route | What | Slice |
|---|---|---|
| `GET /actuator/health` | liveness and readiness | J1-2, J1-8 |
| `GET /fhir/metadata` | capability statement, read-only | J1-4 |
| `GET /fhir/Patient/{id}`, `GET /fhir/Patient?_id=` | read and search | J1-4 |
| `GET /fhir/{Condition,Observation,MedicationRequest,Encounter}?patient=` | search by patient | J1-5 |
| `POST /eligibility` | payer answer, per Coverage Check's `docs/mock-payer.md` and its ADR 0009 | J1-7 |

**What `/eligibility` is.** It is the payer eligibility check: in the real world an X12 270 request and 271 response between a provider and a payer, and in FHIR a `CoverageEligibilityRequest` and `CoverageEligibilityResponse`. Here it is a plain answerer: it reads `members.json` for the member's coverage period and state and answers "is this member covered on this date?" in a FHIR-shaped response, plus the mock-payer JSON body Coverage Check already speaks. It is **not** a second simulated payer: Coverage Check owns the mock payer with its limits and faults. **Decided (Dan):** it returns a minimal-subset FHIR `CoverageEligibilityResponse` (HAPI models it), not only the mock-payer JSON body. The JSON body of Coverage Check's protocol stays available, so Coverage Check can still call it; J1-7's contract table covers both shapes.

Eligibility body, results (`active`, `inactive`, `member_not_found`, `multiple_matches`), error table and idempotency rules are **copied by reference, not restated**: the contract test table in J1-7 is the executable form. Open: key-reuse behaviour if the mock-payer doc is unclear (J1-7 stops and asks).

## 4. How the work is run

Most slices are worked **unattended by night-shift**. That shapes everything:

- **Gate** `./mvnw -B -ntp verify`: no Docker, no secrets, `MAVEN_OPTS=-Xmx768m`, `forkCount=1`, 1800 MB container, 30 minutes, **cold `~/.m2` every slice** (the first build re-downloads; that is time, not failure).
- The runner **refuses diffs that touch** `.github/workflows`, Dependabot config, rulesets and release config. So the CI file, any image-publish or release workflow, and Dependabot grouping are Dan's or interactive.
- Anything that needs Docker is a CI-only job (ADR 0007). The runner then sees breakage only as red CI, with one re-run.
- The gate runs on the in-process H2 profile; PostgreSQL runs only in CI (Testcontainers) and in docker compose (ADR 0006, 0007).
- Night-shift has **no `java` stack image** today (`STACKS = ("node22", "python")`). Dan decided the image comes first (A1); `Fleet: no` here changes to `Fleet: yes`, and `fleet:in` is added, only after that image exists. Until then slices are worked interactively.
- Labels `slice`, `slice:approved`, `slice:running`, `slice:pr`, `slice:blocked`, `needs:dan`, `fleet:in` exist. `fleet:in` is added by Dan only after the image exists.

## 5. Slice plan

Form per the fleet contract: Goal, Done when, Area, Size (words), Depends on, Needs from Dan, Stop and ask if. These are summaries; the issue holds the full text. No durations.

### Before this repo can build (other repos, Dan)
- **A1** night-shift `java` image, **first** (Dan-supervised; JDK 21, git, curl, non-root user, Claude Code; entry in its stack list; smoke check).
- **A2** synthetic-cohort onboarding PR (fleet contract).
- **J1-0a** `synthetic-cohort pack` writes a deterministic `synthetic-cohort-<version>.tar.gz` and `.sha256`. Small, safe unattended after A2.
- **J1-0b** release workflow, or a manual `gh release create`, and the first Release for `v0.3.0`. **Stops for Dan** (a workflow and a published release).

### In this repo
- **J1-1 (this PR)** spec, ADRs, CLAUDE.md, CI skeleton, templates. **Not in this PR, and why:** the Maven wrapper, pom and a passing test. The machine that wrote this PR has no JDK, so generating the wrapper and proving a green build was not possible; faking it would put an unverified build in the repo. They move to J1-2. CI's `build` job says "no wrapper yet" and passes until then (see §6).
- **J1-2 Skeleton, wrapper and HAPI on Boot 4.0.x (done: wrapper, pom, health endpoint and test; HAPI probe result in `docs/hapi-boot4-probe.md`: works; the `RestfulServer` itself is rebuilt for real in J1-4).** Goal: a Maven wrapper, a pom with the ADR-0002 versions (Java 21, Boot 4.0.x), a health endpoint, and one HAPI `RestfulServer` answering `/fhir/metadata` and one fixture Patient read on the `h2` profile, under `MAVEN_OPTS=-Xmx768m`. Done when: gate green locally and in the runner image; hand-over comment records wall time and download pain in words; HAPI starts on Boot 4.0.x or the slice stops and asks (ADR-0003). Area: whole repo except `.github/`. Size: small to medium; split the spike from the skeleton if large. Depends on: A1 (for the runner proof), this PR merged. Needs from Dan: remove the CI guard (workflow edit), add the Maven ecosystem to Dependabot. Stop and ask if: HAPI will not start on Boot 4.0.x, or the gate needs more than 1800 MB or Docker. **Probe slice: run alone first.**
- **J1-3 Fetch and verify the cohort at build time.** Release asset, sha256, `manifest.json` per file; tampered fixture test, no network in tests. Small to medium. Depends on J1-0b, J1-2. Safe.
- **J1-4 Store, loader, and Patient read and search.** Flyway migrations (plain SQL, both H2 and PostgreSQL), a loader that fills the tables from the verified bundles, then Patient read and search through HAPI resource providers; found, not found, FHIR error body; capability says read-only. Medium; split store and loader from the endpoints if large. Depends on J1-3 (or a fixture) and J1-2. Safe.
- **J1-5 Clinical resources by patient.** Counts match `synthetic-cohort check` for the same bundles (stated as words in a comment, not copied figures); the hand-written instruction text appears as data and is never interpreted. Medium; split by resource if large. Depends on J1-4. Safe.
- **J1-6 Startup integrity check.** Refuse to start if the data does not match the manifest, naming the file. Small. Depends on J1-3. Safe.
- **J1-7 Payer eligibility endpoint.** Contract test table for every `result` and every error status except fault-injection ones. Medium. Depends on J1-3. Returns a minimal `CoverageEligibilityResponse` plus the mock-payer JSON (see §3). Needs from Dan: nothing (decided). Safe.
- **J1-8 Observability and a container.** Probes, OpenTelemetry (off by default, env-configured, in-memory exporter in the test), structured logs; an image built without a Docker daemon (Jib, or buildpacks in CI only). Medium; split probes and logs from the image. **Image publish and any workflow are Dan's.** Depends on J1-4.
- **J1-9 Testcontainers integration against PostgreSQL.** The `integration` Maven profile runs the store and endpoint tests on real PostgreSQL; its own CI job, in `CI required`'s `needs:`. Small. The CI job is a workflow edit, so **Dan applies it**; the test code is safe. Depends on J1-4.
- **J1-10 Java MCP server (OPTIONAL, later, after J1-7, not on the critical path; part of Dan's AI layer).** Which tools, what it adds next to the Python server in fhir-over-mcp, Spring AI versus the MCP Java SDK versus LangChain4j. **Stops for Dan** (design).
- **J1-11 Move to Spring Boot 4.2.** The upgrade story for ADR-0002: bump Boot, check HAPI on it, write a superseding ADR or record the failure honestly. Small to medium. Runs when HAPI ships a release built on Boot 4.1 or later, or when Dan says. **Stops for Dan** (version change).
- **J1-12 docker compose for the app and PostgreSQL.** Compose file and a README run section; the compose smoke test is CI-only. Small. Depends on J1-4. Workflow edit, if any, is Dan's.
- **Later:** Coverage Check adopts `/eligibility` as its payer (Dan decides; a slice in that repo); a Synthea contribution (not looked at).

### Order
A1 (first), A2, J1-0a, J1-0b, this PR, J1-2 (alone, as the probe), then J1-3, J1-4, J1-5 (one lane, three deep), then J1-6, J1-7, J1-8, J1-9, J1-12. J1-10 and J1-11 wait for Dan.

## 6. Known gaps in this planning PR

- **CI's `build` job is a stub until J1-2.** It reports "no build yet" and passes, so `CI required` is green with nothing built. J1-2 removes the guard (Dan edits the workflow). Do not read a green check on this PR as a passing build.
- Gitleaks and the ruleset JSON are untested here: the ruleset must be applied by Dan after the first CI run exists (`gh api repos/djwirz/cohort-api/rulesets -X POST --input .github/rulesets/protect-main.json`).
- Boot 4.0 leaves open-source support on 2026-12-31 (ADR 0002); that is accepted risk with J1-11 as the upgrade story.
- Nothing was compiled. Version facts were read from Maven Central and release pages on 2026-12-26; support dates came from endoflife.date and should be rechecked on spring.io.

## 7. Decisions (Dan, 2026-12-26) and what is still open

Decided, with the ADR that records each:
1. **Boot 4.0.x, HAPI 9.0.1 server module** (ADR 0002, 0003). Dan: older versions are common in real healthcare, so use the line HAPI is tested on. Risk stated plainly: 4.0 loses open-source support on 2026-12-31; J1-11 is the move to 4.2. No Boot 4.2 gate.
2. **Java 21** (ADR 0002): practical LTS, virtual threads for J2, HAPI baseline is 17.
3. **Maven with the wrapper** (ADR 0004).
4. **Release asset, with a release workflow in synthetic-cohort, always** (ADR 0005). J1-0b stays with Dan or an interactive session.
5. **PostgreSQL**, with an H2 profile for the unattended gate and Postgres in CI and docker compose (ADR 0006).
6. **Testcontainers, CI-only** (ADR 0007).
7. **Night-shift `java` image first**; `Fleet: yes` waits for it.
8. **Success is qualitative:** a runnable public service with tests, CI, ADRs and an honest case study; no numbers, and no hosted demo unless free and easy.
9. **MIT license kept.**
10. **`/eligibility`:** a plain answerer (§3). Dan asked whether I know what it is; §3 says.

Also decided (Dan, 2026-12-26): the pitch line stays; no market-skills section or scorer run; target rung stays at 3 and is revisited only if Coverage Check adopts the endpoint; J1-7 returns a FHIR `CoverageEligibilityResponse` (§3); J1-10 stays an optional later slice.

HAPI on Boot 4.0.x (J1-2, 2026-12-27): **works**, see `docs/hapi-boot4-probe.md`; ADR-0003 stands.

Still open:
- AWS credit coverage: being researched by build-plan, J3 only; not a question for Dan.
- A1 (the night-shift image), A2, J1-0a and J1-0b in other repos: not started.
