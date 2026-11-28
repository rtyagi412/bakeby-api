---
name: build-feature
description: Step 4 of the feature pipeline. Implement an approved plan.md by delegating to the implementer agent. Use after the plan is approved.
---

# Build feature

Write the code for an approved plan.

**Input:** `docs/features/<NNN>-<slug>/plan.md`
**Output:** code changes on a feature branch; plan tasks ticked off.

## Steps
1. Create a branch `feat/<NNN>-<slug>` from `main` if not already on one.
2. Hand the plan to the **implementer** subagent. It builds one block at a time (B1, B2 ...), in order, and updates each block's status and Done-when boxes in `plan.md`.
3. After implementation, check it compiles.
4. Report what was built and any deviations from the plan. Next step: `test-feature`.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill. -->
