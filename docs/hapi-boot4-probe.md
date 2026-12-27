# HAPI FHIR 9.0.1 on Spring Boot 4.0.x: probe result (J1-2)

Date: 2026-12-27 · Settles the open question in ADR-0003 · Probe code: commit `8e0eac4` (removed in the commit after it; J1-4 builds the real server)

## Result: works

HAPI FHIR 9.0.1's plain `RestfulServer` (`hapi-fhir-structures-r4` and `hapi-fhir-server`, no JPA, no starter) starts and serves requests inside Spring Boot 4.0.11 on Java 21. ADR-0003's decision (option 1) stands. No new ADR.

## What was run
A throwaway test (`@SpringBootTest`, random port, `h2` profile) registered a `RestfulServer` as a `ServletRegistrationBean` at `/fhir/*` with one hand-written resource provider that reads an invented fixture Patient. It checked, over real HTTP:
- `GET /fhir/metadata` returns a `CapabilityStatement` for FHIR 4.0.1.
- `GET /fhir/Patient/fixture-1` returns the fixture; an unknown id returns 404 with a FHIR OperationOutcome.
- `GET /actuator/health` still answers `UP` next to the HAPI servlet.

## Observations
- Dependency alignment: HAPI 9.0.1 pulls Jackson 3 (`tools.jackson` 3.1.9) plus `jackson-annotations` 2.21, which is how Boot 4 itself works. No duplicate or clashing Jackson on the classpath, and no version pin was needed.
- No startup errors. The only warning from HAPI was the expected 404 log line. Other warnings came from Mockito's self-attaching agent (JDK 21), not from HAPI.
- Under `-Xmx768m` in a container capped at 1800 MB the gate passed. Gate wall time in a throwaway Temurin 21 container (not the night-shift image): about 40 seconds cold (wrapper downloads Maven, then all dependencies), about 20 seconds with a warm `~/.m2`, with the HAPI probe included.

## Not shown
- The HAPI server running on Boot 4.1 or 4.2 (J1-11 still owns that).
- Search, paging, `_include`, content negotiation beyond JSON, or anything past a read and the capability statement.
- A run inside `night-shift/java:local`; that image was not on the machine that wrote this PR.
