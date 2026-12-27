# ADR-0002: Java and Spring Boot versions

- Status: accepted (Dan, 2026-12-26)
- Date: 2026-12-26

## Context
Checked on 2026-12-26 against official sources (Maven Central metadata, the Spring Boot GitHub releases, the Adoptium API; support dates from endoflife.date, which tracks the Spring pages, so **verify the dates on spring.io**):

| Item | Current | Notes |
|---|---|---|
| Java | 25 is the newest LTS; 21 is the previous LTS | Boot 4.0 runs on Java 17 to 25; HAPI 9 compiles for 17. |
| Spring Boot 4.2 | 4.2.1 | open-source support to 2027-12-31 |
| Spring Boot 4.1 | 4.1.4 | support to 2027-07-31 |
| Spring Boot 4.0 | 4.0.11 | **open-source support ends 2026-12-31**, five days after this ADR |
| Spring Boot 3.5 | 3.5.16 | support ended 2026-06-30 |

HAPI FHIR 9.0.1 is built and tested on Boot 4.0.9 (ADR-0003).

## Options considered
1. **Java 21, Boot 4.0.x.** The widely deployed LTS, virtual threads (J2 reuses them), above HAPI's Java 17 baseline; the Boot line HAPI is tested on.
2. **Java 25, Boot 4.2.x.** Newest everything, longest support; HAPI untested there.
3. **Java 25, Boot 4.0.x.** HAPI's line on the newest LTS; less common in the field.
4. **Boot 3.5.x.** Out of support. Rejected.

## Decision
**Java 21 (Temurin) and Spring Boot 4.0.x** (4.0.11 at the time of writing), set once in the pom and mirrored in `CLAUDE.md` and `ci.yml`.

## Why
Dan's call: older versions are common in real healthcare, so prefer the line the key library is tested on, and a practical, widely deployed LTS. A project that runs the stack the way healthcare shops do is a feature here.

## Consequences
- **Plain risk: Boot 4.0 leaves open-source support on 2026-12-31.** After that, patch releases for 4.0 come only from commercial support. Dependabot may stop offering 4.0 patches, and security fixes may land only on 4.1 and 4.2. We accept that; it is a known, dated risk, not an oversight.
- **Upgrade story: slice J1-11 "move to Boot 4.2"** (plan §5) is a planned slice, not an afterthought. It bumps Boot, checks HAPI on it, and writes a superseding ADR or records the failure honestly. It runs when HAPI publishes a release built on 4.1 or later, or when Dan decides to, whichever is first.
- Java 21 is the version in `ci.yml`, the pom, `CLAUDE.md` and the night-shift `java` image (A1). One version in all four places.
- Native-image comparison (J3) may want a newer JDK; that is J3's ADR, not this one.
