# ADR-0001: Record architecture decisions

- Status: accepted
- Date: 2026-12-26

## Context
cohort-api is built in the open, mostly by slices that the night-shift runner works unattended. Decisions made in chat are lost, and decisions made silently in code cannot be reviewed.

## Options considered
1. **ADRs in the repo**, reviewed in pull requests like code. Cost: a short file per decision.
2. **Decisions in PR descriptions only.** No extra files, but scattered once merged.
3. **One design doc kept current.** Easy to read, but the history of changed minds is lost.

## Decision
Option 1, in the kit's `adr.md` format (Status, Date, Context, Options considered, Decision, Why, Consequences).

## Why
Unattended sessions read `docs/adr/` to learn why the code looks the way it does, so the record has to live next to the code.

## Consequences
- ADRs 0002 to 0007 were written as **proposed** in planning PR #1; Dan's answers on 2026-12-26 made each `accepted` before merge, and the Status line says so. Merging is the acceptance. Nothing in `docs/spec.md` is final until its ADR is accepted.
- A merged ADR is not rewritten. A new ADR supersedes it and the old one says "superseded by ADR-n". Typos and broken links are fixed in place.
- A slice that would break an accepted ADR stops and asks.
