# ADR-0003: HAPI FHIR compatibility and how much of HAPI to use

- Status: accepted (Dan, 2026-12-26)
- Date: 2026-12-26

## Context
The planning notes could not confirm any HAPI release for Spring Boot 4. Checked on 2026-12-26 on Maven Central:

- Newest HAPI FHIR is **9.0.1** (2026-12-10); 9.0.0 on 2026-11-18; the 8.x line is still released (8.12.2).
- HAPI 9.0.1's parent pom builds against **Spring Boot 4.0.9** and **Spring Framework 7.0.10**, compiles for **Java 17**, and uses both Jackson 3 and a legacy Jackson 2 line; Jakarta Servlet 6.1. HAPI 8.12.x builds on Spring 6.2 (a Boot 3.x library).
- Artifacts at 9.0.1: `hapi-fhir-structures-r4`, `hapi-fhir-server`, `hapi-fhir-spring-boot-starter`. The `hapi-fhir-jpaserver-starter` on Maven Central is stale (5.4.0); it is a separate app, not a dependency.
- **Not verified:** HAPI 9.0.x on Boot 4.1 or 4.2 (built and tested on 4.0.9 only). Nothing here has been compiled; the pom is evidence of the build target, not of runtime behaviour. This is why the Boot line is chosen to be HAPI's.

## Options considered
1. **Boot 4.0.x + HAPI 9.0.1** `hapi-fhir-structures-r4` and `hapi-fhir-server` (a plain `RestfulServer` servlet with our own resource providers over our store; not the JPA server). HAPI's own tested combination.
2. **Boot 4.2.1 + the same HAPI modules.** Newest line; untested together.
3. **Boot 4.2.1, HAPI as model and parser only**, with our own Spring MVC controllers. Lowest compatibility risk on a new Boot, weaker skill story.
4. **Boot 3.5 + HAPI 8.12.** Out of support. Rejected.

## Decision
**Option 1.** HAPI 9.0.1 `structures-r4` and `server` on Boot 4.0.x, plain `RestfulServer`, no HAPI JPA. If J1-2 shows the server module will not start on Boot 4.0.x, stop and ask; the fallback is option 3 on the same Boot line, recorded in a superseding ADR.

## Why
Dan's call: prefer the version line the library is tested on. The Boot 4.2 spike is **no longer the gate**; it is the later slice J1-11 (ADR-0002).

## Consequences
- J1-2 proves HAPI starts on Boot 4.0.x before anything else is built on it.
- Boot's support end on 2026-12-31 (ADR-0002) is the price of staying on HAPI's tested line.
- HAPI's persistence is ours (ADR-0006): resource providers read from Postgres or H2 through our own store, not from HAPI's JPA tables.
- Revisit when HAPI publishes a release built on Boot 4.1 or later; that triggers J1-11.
