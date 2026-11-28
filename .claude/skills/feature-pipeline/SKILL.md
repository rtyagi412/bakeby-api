---
name: feature-pipeline
description: Run a feature end to end - intent, spec, plan, build, test, review, open PR - pausing for user approval after intent, spec and plan. Use when the user wants to take a feature from idea to PR.
---

# Feature pipeline

Run the steps in order. Each step is its own skill; use them, don't improvise.

| # | Skill | Produces | Agent | Wait for approval? |
|---|-------|----------|-------|--------------------|
| 1 | `write-intent` | `docs/features/<NNN>-<slug>/intent.md` | - | yes |
| 2 | `write-spec` | `spec.md` | - | yes |
| 3 | `write-plan` | `plan.md` | - | yes |
| 4 | `build-feature` | code on `feat/<NNN>-<slug>` | implementer | no |
| 5 | `test-feature` | tests + passing run | tester | no |
| 6 | `review-feature` | findings, fixes | reviewer | no |
| 7 | `open-pr` | GitHub PR | - | - |

If the user starts mid-way (for example with an existing spec), begin at that step.
If any step fails (tests red, blocking review finding), loop back to `build-feature` with the findings.

## Details from Rahul
<!-- TODO: Rahul will add specifics for the pipeline. -->
