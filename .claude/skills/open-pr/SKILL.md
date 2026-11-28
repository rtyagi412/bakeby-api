---
name: open-pr
description: Step 7 of the feature pipeline. Push the feature branch and open a GitHub pull request that links the intent, spec and plan. Use after review is clean.
---

# Open PR

**Input:** a reviewed, tested feature branch.
**Output:** a GitHub pull request.

## Steps
1. Make sure tests pass and the working tree is committed (Conventional Commit messages).
2. Push the branch.
3. Open a PR into `main`:
   - **Title**: `feat(<area>): <summary>`
   - **Body**: summary, links to `intent.md` / `spec.md` / `plan.md`, acceptance criteria checklist,
     test results, reviewer findings and how they were resolved.
4. Share the PR link with the user.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill. -->
