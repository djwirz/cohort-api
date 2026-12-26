# ADR-0005: How the cohort is pinned and read

- Status: accepted (Dan, 2026-12-26: a release workflow in synthetic-cohort, always). Blocked in practice on J1-0a and J1-0b there
- Date: 2026-12-26

## Context
The data lives in `djwirz/synthetic-cohort`: FHIR R4 bundles from Synthea (39 bundle files, about 23 MB), `members.json` (payer coverage per patient) and `manifest.json` (sha256 per file). Tags `v0.1.0`, `v0.2.0`, `v0.3.0` exist. There is **no GitHub Release and no asset**, and the repo is Python (the data is inside the package at `src/synthetic_cohort/data/`). A Java build cannot `uv add`.

## Options considered
1. **Release asset** (`synthetic-cohort-<version>.tar.gz` plus a `.sha256`), downloaded at build time over plain HTTPS from the GitHub Release, checked against a sha256 written in this repo's pom, then each file checked against `manifest.json`. Needs J1-0a (a `pack` command) and J1-0b (a Release for `v0.3.0`) first. Public download, no token.
2. **Git tag, fetched directly** (`git clone --depth 1 --branch v0.3.0`, or `https://github.com/djwirz/synthetic-cohort/archive/refs/tags/v0.3.0.tar.gz`). No new work in synthetic-cohort, but the archive's hash is not guaranteed stable across GitHub's archive-format changes, and it carries the whole repo.
3. **Git submodule.** Pinned by commit, no download step, but clones everything, and unattended sessions with a cold container would need `--recurse-submodules`.
4. **Copy the data into this repo.** Fastest, but 23 MB of duplicated data that drifts from the source of truth. Rejected.

## Decision
**Option 1**, with a **release workflow in synthetic-cohort, always** (no manual `gh release create`): each `v*` tag publishes a Release carrying the asset and checksum. The version, URL and sha256 are properties in the pom, verified at build time (J1-3) and again at startup (J1-6). J1-0b (the workflow, the first Release for `v0.3.0`) is a workflow edit and a published release, so it stays with Dan or an interactive session. Until it is merged, J1-2 and the store slice use a small hand-made fixture of two or three bundles in `src/test/resources`.

## Why
A checksum-pinned release asset is reproducible and cheap to verify, and it is the only option where the thing downloaded is exactly what `manifest.json` describes.

## Consequences
- J1-3 depends on J1-0b (Dan: a published Release is not unattended work).
- A data change in synthetic-cohort is a new version, and bumping it here is a slice with a new sha256.
- The build needs network on a cold cache (the runner has egress). Tests never use the network; tampering tests use a fixture.
- README of synthetic-cohort still says `v0.2.0` while `v0.3.0` exists; that fix belongs to that repo.
