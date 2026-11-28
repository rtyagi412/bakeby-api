---
name: write-spec
description: Step 2 of the feature pipeline. Turn an approved intent.md (requirements) into spec.md, a technical specification of API, data model, behaviour, errors and testable acceptance criteria, traced back to every requirement. Use after the intent is approved.
argument-hint: <feature folder or NNN, e.g. 002 or docs/features/002-catalog-read-api>
---

# Write spec (requirements -> technical specification)

`intent.md` says **what** is needed. `spec.md` says **exactly how the system will behave** from the
outside and what changes inside: API contract, data model, behaviour rules, error handling, and
acceptance criteria precise enough to test. The plan, code and tests are all built from this file.

**Input:** `docs/features/<NNN>-<slug>/intent.md` (status Approved). `$ARGUMENTS` picks the feature;
if empty, use the most recent feature folder with an intent but no spec, and say which one.
**Output:** `docs/features/<NNN>-<slug>/spec.md`

Do not write code or the task plan in this step.

## 1. Read everything first
- `intent.md` in full, `CLAUDE.md` conventions, earlier specs in `docs/features/`.
- Existing code, entities and **all migrations**, so the spec builds on the real schema and API.
- If the intent is not Approved or has blocking open questions, stop and say so.

## 2. Design, then check gaps with the user
Work out the technical design for every requirement. Where the intent leaves a technical choice open,
**propose an answer with a one-line reason** and ask in one short round (use `AskUserQuestion` for
choices). Typical gaps: exact endpoint shape, field names, paging/sorting defaults, status codes,
validation limits, index choices, migration strategy for existing data.
Don't re-open decisions already recorded in the intent's Decisions table. If something in the intent
looks wrong or conflicts with existing code, raise it instead of quietly changing it.

## 3. Write spec.md
Use the template below. Rules:
- **Trace everything.** Every FR, BR, EC and NFR from the intent appears in the traceability table,
  mapped to the spec sections and acceptance criteria that cover it. No orphans either way.
- **Be exact.** Real paths, JSON field names and types, HTTP status codes, table and column names,
  constraint names, validation limits. Follow `CLAUDE.md` conventions (Problem Details errors,
  `/api/v1`, records, NUMERIC money, Flyway naming).
- **Acceptance criteria** are numbered `AC-1...`, written as Given / When / Then, one behaviour each,
  each testable by an automated test. Include error and edge cases, not just the happy path.
- Say what is **not** changing (non-goals) so the implementer doesn't wander.

## 4. Self-check, then hand over
Before showing it, check: every intent item is traced; every endpoint has success and error responses;
every new column has a type and nullability; every AC is testable. Fix gaps.
Show the file path, a short summary and any assumptions you made, then stop.
Next step is `/write-plan`, only after the user approves (set **Status: Approved**).

## spec.md template
````markdown
# <NNN> <Feature name>: Spec

- **Status:** Draft | Approved
- **Date:** <YYYY-MM-DD>
- **Intent:** [intent.md](./intent.md)

## 1. Overview
<What changes, in 3-5 sentences. Components touched (packages, tables, endpoints).>

## 2. API contract
### `GET /api/v1/...`
- **Purpose:** ... (FR-1)
- **Auth:** none | customer JWT
- **Path / query params:**
  | Name | Type | Required | Default | Rules |
  |------|------|----------|---------|-------|
- **Response 200:**
  ```json
  { "field": "type and example" }
  ```
- **Errors:**
  | Status | When | Problem `type` / title |
  |--------|------|------------------------|
  | 404 | ... | ... |

## 3. Data model
### New / changed tables
| Table | Column | Type | Null | Default | Constraint / index |
|-------|--------|------|------|---------|--------------------|

- **Migrations:** `V<NNN>__<name>.sql`: ...
- **Seed data:** ...
- **Existing data impact:** ...

## 4. Behaviour and business rules
- **BR-1** -> how it is enforced (layer, check, resulting error)
- Flow / state transitions (table or simple diagram if there are states)

## 5. Edge cases and error handling
| Intent ref | Situation | System behaviour | Response |
|------------|-----------|------------------|----------|
| EC-1 | ... | ... | 409 ... |

## 6. Non-functional
| Intent ref | Requirement | How it is met |
|------------|-------------|---------------|
| NFR-1 | ... | index on ..., paging max 50 |

## 7. Acceptance criteria
- **AC-1** (FR-1) Given ..., when ..., then ...
- **AC-2** (EC-1) Given ..., when ..., then ...

## 8. Traceability
| Intent item | Spec section | Acceptance criteria |
|-------------|--------------|---------------------|
| FR-1 | 2, 3 | AC-1, AC-2 |

## 9. Non-goals
- ...

## 10. Assumptions and open questions
| # | Item | Owner |
|---|------|-------|
````
