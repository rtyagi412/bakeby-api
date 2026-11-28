---
name: build-feature
description: Step 4 (last) of the feature pipeline. Build an approved feature by looping implement -> test -> review per plan block using the implementer, tester and reviewer subagents, then push the branch and open a GitHub PR once everything is done. Use after intent, spec and plan are approved.
argument-hint: <feature folder or NNN, e.g. 002>
---

# Build feature (implement -> test -> review loop, then PR)

This skill does three things, in a loop, until the whole feature is done:
**implement** (implementer agent) -> **test** (tester agent) -> **review** (reviewer agent).
When every block passes, it pushes the branch and opens a pull request.

You are the orchestrator: you call the subagents, pass them the right inputs, read their reports and
decide what happens next. You do not write feature code or tests yourself.

**Input:** `docs/features/<NNN>-<slug>/` with `intent.md`, `spec.md` and `plan.md`, all **Status: Approved**.
`$ARGUMENTS` picks the feature; if empty, use the latest feature with an approved plan and say which one.
**Output:** the implemented and tested feature on `feat/<NNN>-<slug>`, and an open GitHub PR.

## 0. Pre-flight
1. Check that all three docs exist and are Approved. If any is not, stop and tell the user which step to run.
2. Make sure the working tree is clean, then create or switch to the branch `feat/<NNN>-<slug>` from an
   up-to-date `main`.
3. Check that Docker is running, because Testcontainers needs it. If it isn't, stop and tell the user.
4. Read `plan.md`. Blocks already marked `done` are skipped, so a stopped build can be resumed.

## 1. The loop, one block at a time
For each block in plan order (B1, B2, ...), whose dependencies are done:

```
attempt = 1
loop:
  IMPLEMENT  -> implementer(block, intent, spec, plan, feedback from last round if any)
  TEST       -> tester(block, spec ACs, changed files)
                 if tests fail because of a code bug: feedback = failures; attempt++; continue loop
  REVIEW     -> reviewer(block, intent, spec, plan, diff for this block, test report)
                 if verdict = CHANGES REQUIRED: feedback = blocking findings; attempt++; continue loop
  done: mark block done in plan.md, commit, next block
  if attempt > 3: stop the loop and ask the user (see "When to stop")
```

The inputs for each agent:
- **implementer**: the block id, the paths to `intent.md`, `spec.md` and `plan.md`, and the feedback from
  the previous round, quoted exactly (test failures or blocking review findings).
- **tester**: the block id, the paths to `spec.md` and `plan.md`, and the list of files the implementer changed.
- **reviewer**: the block id, the paths to all three docs, the block's diff (`git diff` since the last
  block commit), and the tester's report.

After a block passes:
1. Update `plan.md`: set the block's Status to `done` and tick its Done-when boxes.
2. Commit with a Conventional Commit message, e.g. `feat(catalog): B2 list products for a store`.
3. Give the user a one-line progress note, e.g. "B2 done (AC-3, AC-4), 2 of 5 blocks."

Non-blocking review findings don't hold up a block. Collect them for the PR description.

## 2. Final check once all blocks are done
1. Run the full build: `./mvnw -B verify`. It must be green.
2. Call the **reviewer** once more on the whole branch (`git diff main...HEAD`) in **final** mode. In this
   mode it checks that every spec AC is implemented and tested, and that every intent requirement is traced.
3. If the reviewer finds a gap, loop again on that block (implement, test, review), then repeat this
   final check.

## 3. Push and open the PR
Only when the final check passes:
1. Push the branch: `git push -u origin feat/<NNN>-<slug>`.
2. Open a PR into `main` with `gh pr create`. If `gh` isn't available, give the user the compare URL and the
   PR text to paste.
   - **Title:** `feat(<area>): <feature name>`
   - **Body:**
     ```markdown
     ## Summary
     <2-3 sentences from intent.md>

     Docs: [intent](docs/features/<NNN>-<slug>/intent.md) · [spec](...spec.md) · [plan](...plan.md)

     ## Blocks
     | Block | Covers | Tests |
     |-------|--------|-------|
     | B1 ... | AC-1, AC-2 | 3 passing |

     ## Acceptance criteria
     - [x] AC-1 ... (`TestClass.method`)

     ## Review
     - Rounds per block, and what changed after review
     - Non-blocking findings left for later

     ## How to test
     `./mvnw verify`, then try <endpoint> in /swagger-ui.html
     ```
3. Give the user the PR link and a short summary. Don't merge. Merging is the user's call.

## When to stop and ask the user
- A block still fails after **3 rounds**. Show what was tried, the remaining failures or findings, and your
  recommendation.
- The implementer or reviewer reports that the spec or plan is wrong, contradictory or missing something.
  Don't guess. Propose a change to the doc and wait for approval.
- A change would touch a migration that is already on `main`, add a new dependency, or go beyond the spec.
- Docker, the build tool or GitHub isn't available.

## Rules
- The intent, spec and plan are the source of truth. Code never silently diverges from them.
- Tests are never weakened, skipped or deleted to make the build pass.
- Keep `plan.md` current, so the build can be resumed with `/build-feature <NNN>` at any time.
