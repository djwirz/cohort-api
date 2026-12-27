# cohort-api

A Spring Boot and HAPI FHIR service that serves a public synthetic patient cohort read-only as FHIR R4 and answers payer eligibility checks from the cohort's `members.json`. The data is [synthetic-cohort](https://github.com/djwirz/synthetic-cohort) (Synthea-generated, no real people).

**Status:** early. The skeleton builds (Maven wrapper, Java 21, Spring Boot 4.0.x, a health endpoint and one test), and HAPI FHIR 9.0.1 is probed on Boot 4.0 and works ([result](docs/hapi-boot4-probe.md)). The FHIR endpoints are not built yet.

- [docs/spec.md](docs/spec.md): what it will do, the slice plan, and the open questions
- [docs/adr/](docs/adr/): decisions (Java 21 and Spring Boot 4.0, HAPI FHIR compatibility, Maven, how the cohort is pinned, PostgreSQL with an H2 profile for the unattended gate, Testcontainers in CI only)
- [docs/artifact-spec.md](docs/artifact-spec.md): the artifact spec
- [CLAUDE.md](CLAUDE.md): working rules, including for unattended sessions

## Why Java here

One of three deliberate Java projects, picked because Synthea, HAPI FHIR and Spring are the usual healthcare Java stack. Python is still the default language elsewhere.

## Build

The whole gate is one command, with no Docker and no secrets (needs JDK 21):

```bash
MAVEN_OPTS=-Xmx768m ./mvnw -B -ntp verify
```

## How it is built

Built in the open with Claude Code; each pull request says how AI was used, and what it got wrong. Synthetic data only.

## License

MIT, see [LICENSE](LICENSE).
