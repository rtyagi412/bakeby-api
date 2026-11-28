---
name: write-plan
description: Step 3 of the feature pipeline. Break an approved spec.md into plan.md, an ordered list of small, independently testable requirement blocks, each with its acceptance criteria, tests, files and done check. Use after the spec is approved.
argument-hint: <feature folder or NNN, e.g. 002>
---

# Write plan (spec -> testable requirement blocks)

The plan cuts the whole spec into **blocks**. A block is a small piece of behaviour that can be built,
tested and verified on its own, and that leaves the build green when it is done. The implementer builds
one block at a time, the tester proves each block, and the reviewer checks them against the spec.

**Input:** `docs/features/<NNN>-<slug>/spec.md` (status Approved). `$ARGUMENTS` picks the feature;
if empty, use the latest feature that has a spec but no plan, and say which one.
**Output:** `docs/features/<NNN>-<slug>/plan.md`

Do not write code in this step.

## 1. Read
- `spec.md` in full, `intent.md` for context, `CLAUDE.md`, and the code and migrations it touches.
- If the spec is not Approved, or an acceptance criterion is not testable as written, stop and say so.

## 2. Cut the spec into blocks
Rules for a good block:
- **Testable**: it owns one or more spec acceptance criteria (`AC-n`) and says exactly which tests prove them.
  A block with no AC is only allowed for groundwork (e.g. a migration) and must still have a check.
- **Small**: roughly one sitting of work, a handful of files. Split anything bigger.
- **Vertical where possible**: prefer "list products for a store, end to end" over "all entities, then all
  services, then all controllers". Groundwork blocks (schema, shared error handling) come first only
  when later blocks need them.
- **Independent and ordered**: list dependencies explicitly; a block only depends on blocks above it.
- **Green when done**: after each block, everything compiles and all tests pass.

Every spec AC must belong to exactly one block. Every block must trace to the spec.

## 3. Write each block
For each block give:
- **Goal**: one sentence of behaviour, in user/API terms
- **Covers**: the spec ACs, and the intent items behind them (FR/BR/EC/NFR)
- **Depends on**: earlier blocks, or none
- **Tests first**: the tests that will prove it, named and typed
  (`@WebMvcTest`, `@DataJpaTest` + Testcontainers, `@SpringBootTest`), each tied to an AC
- **Changes**: files to create or modify (migration, entity, repository, service, DTO, controller, config)
- **Done when**: concrete checks, e.g. listed tests pass, `./mvnw verify` green, endpoint visible in OpenAPI

## 4. Self-check, then hand over
Check:
- the coverage table has every spec AC mapped to exactly one block
- the block order respects the dependencies
- no block is too large (split anything over about 8 files)

Show the file path, the list of block titles and anything you had to assume, then stop.
The next step is `/build-feature`, and only after the user approves (set **Status: Approved**).

## plan.md template
````markdown
# <NNN> <Feature name>: Plan

- **Status:** Draft | Approved
- **Date:** <YYYY-MM-DD>
- **Spec:** [spec.md](./spec.md) · **Intent:** [intent.md](./intent.md)
- **Branch:** `feat/<NNN>-<slug>`

## Blocks overview
| # | Block | Covers | Depends on | Status |
|---|-------|--------|------------|--------|
| B1 | <title> | AC-1, AC-2 | - | todo |
| B2 | <title> | AC-3 | B1 | todo |

---

## B1 <title>
**Goal:** <one sentence of behaviour>
**Covers:** AC-1, AC-2 (FR-1, EC-2)
**Depends on:** none

**Tests first**
| Test | Type | Proves |
|------|------|--------|
| `ProductControllerTest.returnsProductsForStore` | `@WebMvcTest` | AC-1 |
| `ProductControllerTest.returns404ForUnknownStore` | `@WebMvcTest` | AC-2 |

**Changes**
- `src/main/resources/db/migration/V00N__....sql`: ...
- `com/bakeby/admin/{entity,repository,service,dto,mapper,controller}/...`: ...

**Done when**
- [ ] Tests above written and passing
- [ ] `./mvnw verify` green
- [ ] <any extra check, e.g. visible in /swagger-ui.html>

---

## B2 <title>
...

## Coverage check
| Spec AC | Block |
|---------|-------|
| AC-1 | B1 |

## Risks and assumptions
- ...
````

The implementer updates each block's **Status** (todo -> in progress -> done) and ticks the
**Done when** boxes as it works.
