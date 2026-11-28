---
name: test-feature
description: Step 5 of the feature pipeline. Write and run tests that prove the spec's acceptance criteria, using the tester agent. Use after build-feature, or whenever code needs tests.
---

# Test

Prove the feature meets its spec.

**Input:** `spec.md` acceptance criteria + the implemented code.
**Output:** new/updated tests, a passing test run, and a criteria-to-test mapping.

## Steps
1. Hand the spec and the changed files to the **tester** subagent.
2. It writes tests for every acceptance criterion, runs them, and reports results.
3. If a test exposes a bug, send it back to the implementer rather than weakening the test.
4. Report the mapping (criterion -> test) and the run result. Next step: `review-feature`.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill (test types, tools, coverage rules). -->
