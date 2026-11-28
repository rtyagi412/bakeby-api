---
name: write-intent
description: Step 1 of the feature pipeline. Take a high-level description of a feature, interview the user (questions, architecture options, edge cases), close the requirements, and write intent.md as the requirements file. Use when the user describes something new to build.
argument-hint: <high-level description of the feature>
---

# Write intent (requirements interview)

The user gives a high-level idea. Your job is to turn it into a **closed, agreed set of requirements**
by asking questions and making suggestions, then write it down as `intent.md`. That file is the
requirements document every later step (spec, plan, build, test, review) works from.

**Input:** `$ARGUMENTS` (the user's high-level description). If empty, ask for it.
**Output:** `docs/features/<NNN>-<slug>/intent.md`

Do not write code, specs or plans in this step.

## 1. Understand before asking
- Read `CLAUDE.md`, `docs/features/*/intent.md` (earlier features), and the code and migrations the
  idea touches, so you don't ask what the repo already answers.
- Restate the idea in two or three sentences and say what you assume. Let the user correct it.

## 2. Interview in rounds
Ask in rounds of **3-5 questions**, most important first. Use the `AskUserQuestion` tool where the
answer is a choice; use plain questions where it is open. For every question:
- give your **suggested answer or a default** and one line on why, so the user can just say "yes";
- offer 2-3 concrete options when there is a real choice.

Cover these areas, skipping any that clearly don't apply:

| Area | What to pin down |
|------|------------------|
| Goal & users | Who uses it, what problem it solves, why now |
| Scope | What is in, what is explicitly out (MVP vs later) |
| User flows | Main flow step by step, alternative flows |
| Business rules | Validation, limits, pricing/stock/availability rules, states and transitions |
| Data | What is stored, relationships, what already exists, seed data needs |
| API / interface | Who calls it, roughly what endpoints or screens are needed |
| Edge cases & errors | Empty, missing, duplicate, invalid, concurrent, out-of-stock, store closed, etc. |
| Non-functional | Performance, paging, security/auth, privacy (PII), observability |
| Dependencies | Other features, external services, things that must exist first |
| Acceptance | How the user will know it's done |

## 3. Make suggestions, don't just ask
Act like a senior engineer advising the user. Proactively bring:
- **Architecture options**: 2-3 approaches (e.g. table design, where logic lives, sync vs async),
  with trade-offs in one line each and **your recommendation**.
- **Edge cases** the user didn't mention, each with a proposed behaviour.
- **Risks and simplifications**: what could be cut to keep the MVP small, what will hurt later.
- **Consistency** with existing features and `CLAUDE.md` conventions.

Keep each round short. Record every answer as you go.

## 4. Close the requirements
Stop interviewing when every area above is answered, deferred on purpose, or marked not applicable.
Then:
1. Show a **summary**: requirements, decisions (with the option chosen), out of scope, open questions.
2. Ask the user to confirm or correct it. Repeat until they say it's closed.
3. Any question still open must be listed as an open question with an owner, not silently decided.

## 5. Write intent.md
- Folder: `docs/features/<NNN>-<slug>/`. `NNN` is the next free 3-digit number in `docs/features`,
  `slug` is short kebab-case (e.g. `002-catalog-read-api`).
- Use the template below. Number every requirement so later steps can refer to it (`FR-3`, `NFR-1`).
- Write in plain language. Requirements say **what**, not how; the chosen architecture goes under
  Decisions.
- Show the file path and a short summary to the user, then stop. The next step is `/write-spec`,
  only after the user approves.

## intent.md template
```markdown
# <NNN> <Feature name>

- **Status:** Approved | Draft
- **Date:** <YYYY-MM-DD>
- **Depends on:** <features or none>

## 1. Summary
<2-3 sentences: what we are building and why.>

## 2. Users and goals
- <who> wants <what> so that <why>

## 3. Scope
**In scope**
- ...
**Out of scope**
- ...

## 4. User flows
1. <main flow, step by step>
- Alternative: ...

## 5. Functional requirements
- **FR-1** ...
- **FR-2** ...

## 6. Business rules
- **BR-1** ...

## 7. Edge cases and error handling
| # | Situation | Expected behaviour |
|---|-----------|--------------------|
| EC-1 | ... | ... |

## 8. Non-functional requirements
- **NFR-1** (performance / security / privacy / observability) ...

## 9. Data
<entities and key fields involved, what exists already, seed data needed>

## 10. Decisions
| # | Decision | Options considered | Chosen | Why |
|---|----------|--------------------|--------|-----|
| D-1 | ... | A / B / C | B | ... |

## 11. Acceptance criteria (high level)
- [ ] ...

## 12. Open questions
| # | Question | Owner |
|---|----------|-------|
```
