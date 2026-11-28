---
name: write-spec
description: Step 2 of the feature pipeline. Convert an approved intent.md into a precise spec (behaviour, API, data, acceptance criteria). Use after the intent is approved.
---

# Spec

Turn an approved intent into a **specification** precise enough to plan and test against.

**Input:** `docs/features/<NNN>-<slug>/intent.md`
**Output:** `docs/features/<NNN>-<slug>/spec.md`

## Steps
1. Read the intent, `CLAUDE.md`, and the relevant existing code/schema.
2. Write `spec.md`:
   - **Behaviour**: what the system does, including edge cases and errors
   - **API contract** (if any): endpoints, request/response shapes, status codes
   - **Data**: tables/columns/migrations affected
   - **Acceptance criteria**: numbered, testable statements (these drive the `test-feature` skill)
   - **Non-goals**
3. Flag anything in the intent that is ambiguous or conflicts with existing code.
4. Show it to the user and stop. Next step: `write-plan`, after approval.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill. -->
