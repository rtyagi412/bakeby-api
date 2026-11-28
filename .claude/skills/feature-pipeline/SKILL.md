---
name: feature-pipeline
description: Run a feature end to end - write-intent, write-spec, write-plan, then build-feature (implement/test/review loop and PR) - pausing for user approval after intent, spec and plan. Use when the user wants to take a feature from idea to PR in one go.
argument-hint: <high-level description of the feature>
---

# Feature pipeline

Run the steps in order. Each step is its own skill, so use the skill rather than improvising.

| # | Skill | Produces | Wait for user approval? |
|---|-------|----------|-------------------------|
| 1 | `write-intent` | `docs/features/<NNN>-<slug>/intent.md` (requirements) | yes |
| 2 | `write-spec` | `spec.md` (contract, data, ACs) | yes |
| 3 | `write-plan` | `plan.md` (testable blocks) | yes |
| 4 | `build-feature` | code + tests on `feat/<NNN>-<slug>`, GitHub PR | no; it loops implementer -> tester -> reviewer per block, then opens the PR |

If the user starts part-way through (for example, a spec already exists), begin at that step.
Mark each doc **Status: Approved** only after the user says so.
