---
name: write-intent
description: Step 1 of the feature pipeline. Capture what the user wants and why as an intent document. Use when the user describes a new feature or change in their own words.
---

# Intent

Turn the user's idea into a short, agreed **intent** before anything else happens.

**Input:** the user's description of a feature or change.
**Output:** `docs/features/<NNN>-<slug>/intent.md` (next free 3-digit number, kebab-case slug).

## Steps
1. Read `CLAUDE.md` and any existing `docs/features/*/intent.md` for context.
2. Ask clarifying questions only where the answer changes the outcome. Keep it to a few.
3. Write `intent.md`:
   - **Problem / goal**: what and why, in the user's words
   - **Users**: who it is for
   - **In scope / out of scope**
   - **Success looks like**: observable outcomes
   - **Open questions**
4. Show it to the user and stop. The next step is the `write-spec` skill, only after the user approves.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill. -->
