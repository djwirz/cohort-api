# ADR-0003: HAPI FHIR compatibility and how much of HAPI to use

- Status: proposed (**open question for Dan**; the options below are not equal)
- Date: 2026-12-26

## Context
The planning notes could not confirm any HAPI release for Spring Boot 4. Checked on 2026-12-26 on Maven Central:

- Newest HAPI FHIR is **9.0.1** (2026-12-10); 9.0.0 on 2026-11-18; the 8.x line is still released (8.12.2 on 2026-12-18).
- HAPI 9.0.1's parent pom builds against **Spring Boot 4.0.9** and **Spring Framework 7.0.10** (properties `spring_boot_version`, `spring_version`), compiles for **Java 17**, and uses Jackson 3 alongside Jackson 2 compatibility (`jackson_tools_version` 3.1.8 and the legacy 2.21 line), Jakarta Servlet 6.1.
- HAPI 8.12.x builds against Spring Framework 6.2, so it is a Boot 3.x library.
- Artifacts exist at 9.0.1: `hapi-fhir-structures-r4`, `hapi-fhir-server`, `hapi-fhir-spring-boot-starter`. The `hapi-fhir-jpaserver-starter` on Maven Central is stale (5.4.0), so the JPA starter is not a Maven dependency option; it is a separate app.
- **Not verified:** that HAPI 9.0.x runs on Boot 4.1 or 4.2 (it is built and tested on 4.0.9 only). Nothing here has been compiled: this machine has no JDK. The compatibility claim above comes from reading HAPI's published pom, which is evidence of the build target, not of runtime behaviour.

So the earlier worry ("no HAPI release supports Boot 4") is probably out of date, but the real question moved: **HAPI targets a Boot line that leaves open-source support in five days** (ADR-0002).

## Options considered
1. **Boot 4.2.1 + HAPI 9.0.1 `hapi-fhir-structures-r4` and `hapi-fhir-server`** (a plain `RestfulServer` servlet with resource providers over the in-memory data; no JPA). Newest line; risk is untested HAPI-on-4.2 runtime behaviour. Proven or refuted by one small spike slice (J1-2) before anything else is built.
2. **Boot 4.2.1, HAPI only as model and parser** (`hapi-fhir-structures-r4`, no server module); our own Spring MVC controllers return FHIR JSON and `OperationOutcome`. Lowest compatibility risk (structures has no Spring dependency of note). Weaker story: we hand-write what the server module gives for free (content negotiation, search parameter parsing, capability statement).
3. **Boot 4.0.11 + HAPI 9.0.1 server.** Exactly HAPI's tested combination. Open-source support ends 2026-12-31.
4. **Boot 4.1.4 + HAPI 9.0.1 server.** Middle ground, same untested risk as option 1 with a shorter support window.
5. **Boot 3.5.x + HAPI 8.12.x.** Both ends of support; rejected.

## Decision
Proposed: **option 1, gated by a spike.** J1-2 is "Boot 4.2.1 starts, HAPI `RestfulServer` serves `/fhir/metadata`, one in-memory Patient read passes, gate green under the runner's memory limit". If the spike fails, drop to option 2 (keep 4.2.1, keep HAPI parsing) before option 3. A failed spike produces a superseding ADR, not a silent workaround.

## Why
The server module is the point of the project (the healthcare-Java skill employers name); option 2 is the fallback that keeps the newest supported Boot line. Option 3 trades support for compatibility, which is the wrong order for a project that will live for months.

## Consequences
- J1-4 (read a Patient) does not start before J1-2 passes.
- Stop and ask if HAPI forces a Boot line this ADR did not choose (plan §3).
- Dependabot cannot be trusted to bump Boot past HAPI's tested line; Boot minor bumps are a slice with the HAPI check built in.
- Revisit when HAPI publishes a release built on Boot 4.1 or later, or its release notes say otherwise.
