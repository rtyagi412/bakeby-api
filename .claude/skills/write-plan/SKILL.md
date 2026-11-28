---
name: write-plan
description: Step 3 of the feature pipeline. Convert an approved spec.md into an ordered implementation plan of small tasks. Use after the spec is approved.
---

# Plan

Turn an approved spec into an **implementation plan** the implementer agent can follow task by task.

**Input:** `docs/features/<NNN>-<slug>/spec.md`
**Output:** `docs/features/<NNN>-<slug>/plan.md`

## Steps
1. Read the spec and the code it touches.
2. Write `plan.md`:
   - **Tasks**: ordered checklist (`- [ ] T1 ...`), each small, with the files it creates or changes
   - **Acceptance criteria covered** by each task (refer to spec numbers)
   - **Tests** to add per task
   - **Risks / decisions** made while planning
3. Show it to the user and stop. Next step: `build-feature`, after approval.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill. -->
