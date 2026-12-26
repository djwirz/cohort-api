# cohort-api

A Spring Boot and HAPI FHIR service that serves a public synthetic patient cohort read-only as FHIR R4 and answers payer eligibility checks from the cohort's `members.json`. The data is [synthetic-cohort](https://github.com/djwirz/synthetic-cohort) (Synthea-generated, no real people).

**Status:** planning. Nothing is built: this repo holds the spec, the architecture decisions (all still *proposed*), and the CI skeleton. The first code slice is J1-2.

- [docs/spec.md](docs/spec.md): what it will do, the slice plan, and the open questions
- [docs/adr/](docs/adr/): decisions (Java and Spring Boot versions, HAPI FHIR compatibility, Maven, how the cohort is pinned, in-memory store, Testcontainers)
- [docs/artifact-spec.md](docs/artifact-spec.md): a **draft** artifact spec, to be corrected by the owner
- [CLAUDE.md](CLAUDE.md): working rules, including for unattended sessions

## Why Java here

One of three deliberate Java projects, picked because Synthea, HAPI FHIR and Spring are the usual healthcare Java stack. Python is still the default language elsewhere.

## Build (not yet)

Once slice J1-2 lands, the whole gate is one command, with no Docker and no secrets:

```bash
./mvnw -B -ntp verify
```

## How it is built

Built in the open with Claude Code; each pull request says how AI was used, and what it got wrong. Synthetic data only.

## License

MIT, see [LICENSE](LICENSE).
