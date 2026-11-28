---
name: review-feature
description: Step 6 of the feature pipeline. Review the feature branch against its spec and plan using the reviewer agent. Use after tests pass and before opening a PR.
---

# Review

Check the change before it goes to GitHub.

**Input:** the branch diff (`git diff main...HEAD`), `spec.md`, `plan.md`.
**Output:** a findings list; fixes applied for anything blocking.

## Steps
1. Hand the diff, spec and plan to the **reviewer** subagent.
2. It reports findings ordered by severity, and whether every acceptance criterion is met.
3. Fix blocking findings (via the implementer), re-run tests, and review again if needed.
4. Report the final findings. Next step: `open-pr`.

## Details from Rahul
<!-- TODO: Rahul will add specifics for this skill (review checklist, severity rules). -->
