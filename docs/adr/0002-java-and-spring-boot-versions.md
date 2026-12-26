# ADR-0002: Java and Spring Boot versions

- Status: proposed (needs Dan's answer; depends on ADR-0003)
- Date: 2026-12-26

## Context
Checked on 2026-12-26 against official sources (Maven Central metadata, the Spring Boot GitHub releases, the Adoptium API; support dates from endoflife.date, which tracks the Spring and Oracle pages, so **verify the dates on spring.io before accepting**):

| Item | Current | Notes |
|---|---|---|
| Java | 25 is the newest LTS (Adoptium lists LTS 8, 11, 17, 21, 25; 27 is the newest feature release) | Spring Boot's docs want JDK 25 for native image (J3). |
| Spring Boot 4.2 | 4.2.1 (2026-12-17) | open-source support to 2027-12-31; Java 17 to 27 |
| Spring Boot 4.1 | 4.1.4 | support to 2027-07-31; Java 17 to 26 |
| Spring Boot 4.0 | 4.0.11 | **open-source support ends 2026-12-31**, five days from now; Java 17 to 25 |
| Spring Boot 3.5 | 3.5.16 | open-source support ended 2026-06-30 |

The Boot line is tied to HAPI FHIR: see ADR-0003, which has the open question.

## Options considered
1. **Java 25, Boot 4.2.1.** Newest LTS and newest line, longest support. Risk: HAPI is built against Boot 4.0 (ADR-0003).
2. **Java 21, Boot 4.2.1.** Older LTS, fully supported by Boot 4.2. Loses virtual-thread and native-image improvements Dan wants to talk about in J3; no gain on the runner.
3. **Java 25, Boot 4.0.11.** Exactly what HAPI builds on, but out of open-source support after 2026-12-31, so the first Dependabot patch release may never come.
4. **Java 17, anything.** The floor for both Boot and HAPI. Nothing to gain.
5. **Boot 3.5.x.** Out of support since June. Rejected.

## Decision
Proposed: **Java 25 (Temurin), Spring Boot 4.2.1**, set once in the pom (`java.version` and `maven.compiler.release`) and mirrored in `CLAUDE.md` and `ci.yml`. If the HAPI spike (J1-2, ADR-0003) fails on 4.2, fall back to Boot 4.1.4, then 4.0.11, and write a superseding ADR.

## Why
Support dates favour 4.2 or 4.1 (4.0 is a dead end in five days). Java 25 is the LTS the J3 native comparison needs, and Boot 4.2 supports it.

## Consequences
- The night-shift `java` image needs JDK 25 (one version across CI, image and docs).
- Dependabot will track Boot patch releases; a Boot minor bump needs its own slice.
- Revisit when Boot 4.3 ships or when HAPI publishes a release built on Boot 4.1 or later.
