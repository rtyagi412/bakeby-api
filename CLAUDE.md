# Bakeby API

Backend for **Bakeby**, a portfolio/learning MVP of a multi-store bakery ordering app (think Theobroma).
Customer-side only: catalog data (stores, categories, products, variants, allergens, per-store
availability) is loaded from Flyway seed migrations. There is no admin UI or admin API. Do not add one unless asked.

## Stack
- Java 25, Spring Boot 4, Maven (use `./mvnw` once the wrapper exists, otherwise `mvn`)
- PostgreSQL (local via `docker compose up -d`), Flyway migrations, Spring Data JPA (Hibernate)
- springdoc-openapi for API docs, Bean Validation, Spring Security + JWT (customer phase)
- Tests: JUnit 5, AssertJ, Spring Boot test slices, Testcontainers PostgreSQL

## Build order (follow it, don't jump ahead)
1. Catalog DB schema (stores, categories, products, variants, allergens, store availability)
2. Flyway seed data for the catalog
3. Catalog read REST APIs with OpenAPI docs
4. Customer side: JWT login, cart, checkout, order tracking

## Commands
- Start Postgres: `docker compose up -d` · Reset DB: `docker compose down -v && docker compose up -d`
- Build + all tests: `./mvnw verify` (needs Docker for Testcontainers)
- Fast compile: `./mvnw -q compile` · Format: `./mvnw spotless:apply` (if Spotless is configured)
- Run app: `./mvnw spring-boot:run` · OpenAPI UI: http://localhost:8080/swagger-ui.html

## Code layout (package-by-feature)
```
com.bakeby
  catalog/   store/   cart/   order/   customer/   auth/
    <feature>/  XxxController, XxxService, XxxRepository, Xxx (entity), dto/ (records)
  common/    error handling, config, shared types
```
Migrations: `src/main/resources/db/migration`. Tests mirror the main package structure.

## Conventions
- **Controllers** are thin: validate input, call a service, return DTOs. Never return JPA entities.
- **DTOs** are Java `record`s in a `dto` subpackage. Map entity -> DTO in the service or a small mapper.
- **Services** own transactions (`@Transactional(readOnly = true)` for reads).
- **Errors**: RFC 9457 Problem Details (`ProblemDetail`) via one `@RestControllerAdvice` in `common`.
- **REST**: plural nouns, `/api/v1/...`, kebab-case paths, camelCase JSON, paging with `page`/`size` for lists.
- **Entities**: `Long` ids from `GENERATED ALWAYS AS IDENTITY`; lazy `@ManyToOne`; no `@Data` on entities;
  avoid N+1 (use `@EntityGraph` or fetch joins for list endpoints).
- **Money**: `NUMERIC(10,2)` <-> `BigDecimal`, currency INR. Never `double`.
- **Time**: `TIMESTAMPTZ` <-> `Instant`/`OffsetDateTime`.
- **Schema naming**: snake_case tables (plural) and columns, FKs named `<table>_id`, explicit constraint names
  (`pk_`, `fk_`, `uq_`, `ck_`, `idx_`).
- Keep the MVP minimal. Prefer plain Spring over extra libraries; ask before adding a dependency.

## Flyway rules (enforced by a hook)
- Files: `V<NNN>__<snake_case_description>.sql`, zero-padded, next free number (V001, V002, ...).
- Seed data migrations use the same sequence with a `seed_` prefix, e.g. `V010__seed_stores.sql`.
- **Never edit a migration that is already on `main`.** Add a new migration instead.
  `.claude/hooks/protect-migrations.sh` blocks such edits. Override only for a deliberate local reset:
  `BAKEBY_ALLOW_MIGRATION_EDIT=1`.
- `ddl-auto` stays `validate`. Hibernate never creates schema.

## Testing
- Repository tests: `@DataJpaTest` + Testcontainers Postgres (no H2).
- Controller tests: `@WebMvcTest` with mocked services.
- End-to-end: `@SpringBootTest` + Testcontainers for key flows only.
- Every new endpoint gets at least one happy-path and one error-path test.

## How features get built (the pipeline)
Every feature goes through these steps, each a skill in `.claude/skills` (run `/feature-pipeline` for all of them):

1. `/write-intent <idea>` -> interviews you (questions, architecture options, edge cases), then writes the requirements file `docs/features/<NNN>-<slug>/intent.md` (user approves)
2. `/write-spec` -> `spec.md`: API contract, data model, errors and Given/When/Then acceptance criteria traced to every intent item (user approves)
3. `/write-plan` -> `plan.md`: the spec cut into small, ordered, independently testable blocks (B1, B2 ...) (user approves)
4. `/build-feature` -> code, via the **implementer** agent
5. `/test-feature` -> tests per acceptance criterion, via the **tester** agent
6. `/review-feature` -> findings and fixes, via the **reviewer** agent
7. `/open-pr` -> GitHub PR linking intent, spec and plan

Don't write feature code without an approved plan.

Hooks (`.claude/settings.json`): block edits to applied migrations; at the end of a turn, format and compile
if Java/pom files changed. Hook scripts are bash (on Windows they run through Git Bash).

## Git
- Branch per change, small PRs, Conventional Commit messages (`feat(catalog): ...`, `fix: ...`, `chore: ...`).
