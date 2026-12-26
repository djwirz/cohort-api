# cohort-api: spec

Status: **Draft for PR #1** · Date: 2026-12-26 · Owner: Dan · Source of the slice numbers: `build-plan/research/java-plan-2026-12-26.md` §3

Every ADR below is **proposed**; Dan's answers decide them. Where a section depends on one, it says so.

## 1. Problem and shape

Other projects (Coverage Check, fhir-over-mcp) use the synthetic cohort as Python data. A Java healthcare service needs the same data behind a FHIR API and a payer to ask about coverage. cohort-api serves the pinned, checksummed cohort **read-only** as FHIR R4 and answers payer eligibility checks from `members.json`. It is the first of three deliberate Java projects (J1; J2 is a third Holdfast, J3 is Java on Kubernetes), chosen to prove Spring, HAPI FHIR and modern Java on healthcare data, not to add features the Python repos already have.

Synthetic data only. No employer data, names or code.

## 2. Non-goals

- Writes of any kind. The capability statement says read-only.
- A database (ADR 0006), or HAPI's JPA server.
- A failure-injecting payer. `POST /eligibility` is a plain answerer; Coverage Check's mock payer keeps fault injection, limits and failure profiles.
- Auth beyond what a public demo needs (nothing hosted in J1). [ask: hosted?]
- Native-image builds in the gate (they do not fit 1800 MB); they are CI or by hand (J3).

## 3. Surface (draft)

| Route | What | Slice |
|---|---|---|
| `GET /actuator/health` | liveness and readiness | J1-2, J1-8 |
| `GET /fhir/metadata` | capability statement, read-only | J1-4 |
| `GET /fhir/Patient/{id}`, `GET /fhir/Patient?_id=` | read and search | J1-4 |
| `GET /fhir/{Condition,Observation,MedicationRequest,Encounter}?patient=` | search by patient | J1-5 |
| `POST /eligibility` | payer answer, per Coverage Check's `docs/mock-payer.md` and its ADR 0009 | J1-7 |

Eligibility body, results (`active`, `inactive`, `member_not_found`, `multiple_matches`), error table and idempotency rules are **copied by reference, not restated**: the contract test table in J1-7 is the executable form. Open: key-reuse behaviour if the mock-payer doc is unclear (J1-7 stops and asks).

## 4. How the work is run

Most slices are worked **unattended by night-shift**. That shapes everything:

- **Gate** `./mvnw -B -ntp verify`: no Docker, no secrets, `MAVEN_OPTS=-Xmx768m`, `forkCount=1`, 1800 MB container, 30 minutes, **cold `~/.m2` every slice** (the first build re-downloads; that is time, not failure).
- The runner **refuses diffs that touch** `.github/workflows`, Dependabot config, rulesets and release config. So the CI file, any image-publish or release workflow, and Dependabot grouping are Dan's or interactive.
- Anything that needs Docker is a CI-only job (ADR 0007). The runner then sees breakage only as red CI, with one re-run.
- Night-shift has **no `java` stack image** today (`STACKS = ("node22", "python")`). Until a night-shift slice adds one, `Fleet: no` here and slices are worked interactively.
- Labels `slice`, `slice:approved`, `slice:running`, `slice:pr`, `slice:blocked`, `needs:dan`, `fleet:in` exist. `fleet:in` is added by Dan only after the image exists.

## 5. Slice plan

Form per the fleet contract: Goal, Done when, Area, Size (words), Depends on, Needs from Dan, Stop and ask if. These are summaries; the issue holds the full text. No durations.

### Before this repo can build (other repos, Dan)
- **A1** night-shift `java` image (Dan-supervised; JDK 25, git, curl, non-root user, Claude Code; entry in its stack list; smoke check).
- **A2** synthetic-cohort onboarding PR (fleet contract).
- **J1-0a** `synthetic-cohort pack` writes a deterministic `synthetic-cohort-<version>.tar.gz` and `.sha256`. Small, safe unattended after A2.
- **J1-0b** release workflow, or a manual `gh release create`, and the first Release for `v0.3.0`. **Stops for Dan** (a workflow and a published release).

### In this repo
- **J1-1 (this PR)** spec, ADRs, CLAUDE.md, CI skeleton, templates. **Not in this PR, and why:** the Maven wrapper, pom and a passing test. The machine that wrote this PR has no JDK, so generating the wrapper and proving a green build was not possible; faking it would put an unverified build in the repo. They move to J1-2. CI's `build` job says "no wrapper yet" and passes until then (see §6).
- **J1-2 Skeleton, wrapper and the HAPI-on-Boot spike.** Goal: a Maven wrapper, a pom with the ADR-0002 versions, a health endpoint, and one HAPI `RestfulServer` answering `/fhir/metadata` with one fixture Patient read, under `MAVEN_OPTS=-Xmx768m`. Done when: gate green locally and in the runner image; hand-over comment records wall time and download pain in words; the result either confirms ADR-0003 option 1 or names the fallback. Area: whole repo except `.github/`. Size: small to medium; split the spike from the skeleton if large. Depends on: A1 (for the runner proof), this PR merged. Needs from Dan: remove the CI guard (workflow edit), add the Maven ecosystem to Dependabot. Stop and ask if: HAPI will not start on Boot 4.2, or the gate needs more than 1800 MB or Docker. **Probe slice: run alone first.**
- **J1-3 Fetch and verify the cohort at build time.** Release asset, sha256, `manifest.json` per file; tampered fixture test, no network in tests. Small to medium. Depends on J1-0b, J1-2. Safe.
- **J1-4 Load bundles into memory; read and search Patient.** Found, not found, FHIR error body; capability says read-only. Medium. Depends on J1-3 (or a fixture) and ADR-0003 accepted. Safe.
- **J1-5 Clinical resources by patient.** Counts match `synthetic-cohort check` for the same bundles (stated as words in a comment, not copied figures); the hand-written instruction text appears as data and is never interpreted. Medium; split by resource if large. Depends on J1-4. Safe.
- **J1-6 Startup integrity check.** Refuse to start if the data does not match the manifest, naming the file. Small. Depends on J1-3. Safe.
- **J1-7 Payer eligibility endpoint.** Contract test table for every `result` and every error status except fault-injection ones. Medium. Depends on J1-3. Needs from Dan: one line confirming it is a plain answerer. Safe after that.
- **J1-8 Observability and a container.** Probes, OpenTelemetry (off by default, env-configured, in-memory exporter in the test), structured logs; an image built without a Docker daemon (Jib, or buildpacks in CI only). Medium; split probes and logs from the image. **Image publish and any workflow are Dan's.** Depends on J1-4.
- **J1-9 Testcontainers integration (optional).** Only if ADR-0007 option 2. `integration` CI job only. Small. **Stops for Dan** first.
- **J1-10 Java MCP server (idea).** Which tools, what it adds next to the Python server in fhir-over-mcp, Spring AI versus the MCP Java SDK versus LangChain4j. **Stops for Dan** (design).
- **Later:** Coverage Check adopts `/eligibility` as its payer (Dan decides; a slice in that repo); a Synthea contribution (not looked at).

### Order
A1, A2, J1-0a, J1-0b, this PR, J1-2 (alone, as the probe), then J1-3, J1-4, J1-5 (one lane, three deep), then J1-6, J1-7, J1-8. J1-9 and J1-10 wait for Dan.

## 6. Known gaps in this planning PR

- **CI's `build` job is a stub until J1-2.** It reports "no build yet" and passes, so `CI required` is green with nothing built. J1-2 removes the guard (Dan edits the workflow). Do not read a green check on this PR as a passing build.
- Gitleaks and the ruleset JSON are untested here: the ruleset must be applied by Dan after the first CI run exists (`gh api repos/djwirz/cohort-api/rulesets -X POST --input .github/rulesets/protect-main.json`).
- Nothing was compiled. Version facts were read from Maven Central and release pages on 2026-12-26; support dates came from endoflife.date and should be rechecked on spring.io.

## 7. Open questions for Dan

1. **Spring Boot and HAPI (ADR 0002, 0003): the one that matters.** HAPI 9.0.1 builds on Boot 4.0.9, but 4.0 leaves open-source support on 2026-12-31. Choose: **(a) Boot 4.2.1 + HAPI server, gated by the J1-2 spike (recommended)**, (b) Boot 4.2.1 with HAPI as model and parser only, (c) Boot 4.0.11 with HAPI server, accepting the support end, (d) Boot 4.1.4 with HAPI server.
2. **Java 25 or 21** (ADR 0002). Recommended 25.
3. **Maven or Gradle** (ADR 0004). Recommended Maven with the wrapper.
4. **Cohort pinning** (ADR 0005): release asset (needs J1-0a and J1-0b first) or tag archive with a recorded hash as the interim. Do you want a release workflow in synthetic-cohort, or a manual `gh release create` for `v0.3.0`?
5. **In-memory or Postgres** (ADR 0006). Recommended in-memory.
6. **Testcontainers wanted as a visible skill?** (ADR 0007) Recommended no, optional J1-9 later.
7. **Night-shift `java` image first, or hold J1 until it exists?** `Fleet: yes` and `fleet:in` wait for it.
8. **Artifact spec:** every `[ask: ...]` in `docs/artifact-spec.md`, especially the success metric, the market-skills list (run the scorer) and whether a public demo is hosted.
9. **License:** I added MIT (the same as token-keeper) without asking. Keep?
10. **J1-7:** is `/eligibility` a plain answerer, not a second mock payer?
