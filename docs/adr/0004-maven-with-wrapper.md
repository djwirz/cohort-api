# ADR-0004: Maven with the wrapper

- Status: accepted (Dan, 2026-12-26)
- Date: 2026-12-26

## Context
The runner runs one command as the gate and has a cold `~/.m2` per slice, 1800 MB per container and 30 minutes (night-shift spec §4). It has no Docker. Maven Central (2026-12-26): Maven 3.9.16 is the newest stable 3.9 release; Maven 4 is only at release candidate 7; the maven-wrapper-plugin is 3.4.0. (**Verify** the wrapper plugin and Maven versions when J1-2 generates the wrapper; it will pin the then-current ones.)

## Options considered
1. **Maven 3.9 with the wrapper (`./mvnw -B -ntp verify`).** Spring Boot's own parent POM gives dependency management for free, which also keeps HAPI/Boot version alignment readable in one place. Most Java healthcare shops use Maven; HAPI itself builds with Maven.
2. **Gradle (`./gradlew --no-daemon check`).** Faster incremental builds, but a heavier daemon for a 1800 MB container, a Kotlin or Groovy script to read, and no gain for a project this size.
3. **Maven 4 (RC).** Not stable. Rejected.

## Decision
Option 1. Gate: **`./mvnw -B -ntp verify`**, with the wrapper committed (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`; no JVM-side global Maven anywhere). `.mvn/jvm.config` sets `-Xmx768m`; Surefire uses `forkCount=1`. The gate uses the `h2` Spring profile; Docker-needing tests are in a separate `integration` profile (ADR-0006, ADR-0007).

## Why
It is the least moving parts for the runner, matches the stack employers use, and the `Gate:` line stays one short command.

## Consequences
- J1-2 adds the wrapper, the pom, one test and the health endpoint; CI's `build` job guard is removed then (a Dan step, since it is a workflow edit).
- Every slice starts with a cold cache and re-downloads dependencies. That costs time, not correctness; J1-2 records it in words.
- Dependabot's `maven` ecosystem entry is added with the pom (Dan).
