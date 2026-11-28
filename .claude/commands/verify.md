---
description: Format, build and run the full test suite, then summarise failures
allowed-tools: Bash(./mvnw:*), Bash(mvn:*), Bash(docker:*), Read, Grep
---

Run the full build for this repo and report the result.

1. Check Docker is running (`docker info`); Testcontainers needs it. If not, say so and stop.
2. If `pom.xml` contains `spotless-maven-plugin`, run `./mvnw -q spotless:apply` first.
3. Run `./mvnw -B verify` (use `mvn` if there is no wrapper). $ARGUMENTS
4. Summarise: pass/fail, number of tests, and for each failure the test name, the assertion or error,
   and the likely cause with file:line. Don't fix anything unless I ask.
