---
description: Review the current branch with the code-reviewer (and db-schema-reviewer if migrations changed)
---

Review my current changes before I open a PR.

1. Run `git diff --stat main...HEAD` and `git status` to see what changed.
2. Use the `code-reviewer` subagent on the change set.
3. If any file under `src/main/resources/db/migration` changed, also use the `db-schema-reviewer` subagent.
4. Merge both reports into one list ordered by severity, drop duplicates, and say which items you
   recommend fixing before merge. Don't change code unless I ask. Extra focus: $ARGUMENTS
