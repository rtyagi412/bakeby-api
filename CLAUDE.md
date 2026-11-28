# Bakeby API

Backend for **Bakeby**, a portfolio/learning MVP of a multi-store bakery ordering app (think Theobroma).
Customer-side only: catalog data (stores, categories, products, variants, allergens, per-store
availability) is loaded from Flyway seed migrations. There is no admin UI or admin API. Do not add one unless asked.

## Stack
- Java 25, Spring Boot 4.2, Maven (`./mvnw`, on Windows `mvnw.cmd`)
- PostgreSQL 18 (local via `docker compose up -d`), Flyway migrations, Spring Data JPA (Hibernate validates only)
- Lombok, MapStruct, Bean Validation, springdoc-openapi, Spring Security + JWT (customer phase)
- Tests: JUnit 5, AssertJ, Spring Boot test slices, Testcontainers PostgreSQL

## Build order (follow it, don't jump ahead)
1. Catalog DB schema (stores, categories, products, variants, allergens, store availability)
2. Flyway seed data for the catalog
3. Catalog read REST APIs with OpenAPI docs
4. Customer side: JWT login, cart, checkout, order tracking

## Commands
- Start Postgres: `docker compose up -d` · Reset DB: `docker compose down -v && docker compose up -d`
- Build, format check and all tests: `./mvnw verify` (needs Docker for Testcontainers)
- Fast compile: `./mvnw -q compile` · Format: `./mvnw spotless:apply`
- Run app: `./mvnw spring-boot:run` · DB settings via `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`

## Code layout: modular monolith
```
com.bakeby
  BakebyApplication
  admin/        catalog: stores, categories, products, variants, allergens, availability (seed data, read-only API)
    controller/ service/ repository/ entity/ dto/ mapper/
  customer/     sign-up/login, cart, checkout, orders, order tracking
    controller/ service/ repository/ entity/ dto/ mapper/
  common/       shared kernel
    exception/  GlobalExceptionHandler (@RestControllerAdvice), BakebyException hierarchy, ErrorCode
    config/     JpaConfig (auditing), CentralMapperConfig (MapStruct defaults)
    persistence/ BaseEntity (id + created_at/updated_at), BaseRepository (getRequired -> 404)
    dto/        PageResponse
    web/        ApiPaths (V1 = "/api/v1")
```
Module rules:
- Request flow is **controller -> service -> repository**. Controllers never call repositories or return entities.
- `customer` uses `admin` only through `admin.service` and `admin.dto`, never its entities or repositories.
  `admin` never depends on `customer`. `common` depends on neither.
- The `admin` module is the catalog. It is loaded by seed migrations and exposes **read-only** endpoints.
  There is no admin UI or write API unless the user asks for one.
- Migrations: `src/main/resources/db/migration`. Tests mirror the main package structure.

## Conventions
- **DTOs** are Java `record`s in the module's `dto` package. Request records carry Bean Validation annotations
  and are taken with `@Valid @RequestBody`.
- **Mappers**: MapStruct interfaces in `mapper`, always `@Mapper(config = CentralMapperConfig.class)` (Spring bean,
  constructor injection, unmapped target field = build error). No hand-written mapping code.
- **Lombok**:
  - Allowed on entities and services: `@Getter`, `@Setter` (only where mutation is needed),
    `@NoArgsConstructor(access = PROTECTED)`, `@RequiredArgsConstructor`, `@Slf4j`.
  - Never use `@Data`, `@EqualsAndHashCode` or `@ToString` on entities. They break lazy loading and JPA identity.
  - Records don't need Lombok.
- **Entities** extend `BaseEntity`, so every table has `id BIGINT GENERATED ALWAYS AS IDENTITY`,
  `created_at TIMESTAMPTZ NOT NULL` and `updated_at TIMESTAMPTZ NOT NULL`. Use lazy `@ManyToOne`. Avoid N+1 with
  `@EntityGraph` or fetch joins on list queries.
- **Repositories** extend `BaseRepository<T, Long>`. Use `getRequired(id, "Product")` for a 404 on missing rows.
- **Services** own transactions (`@Transactional(readOnly = true)` for reads) and are injected with
  `@RequiredArgsConstructor`.
- **Errors**: throw `ResourceNotFoundException` (404), `BusinessRuleException` (422) or `ConflictException` (409),
  or a subclass of one. Add new codes to `ErrorCode`. `GlobalExceptionHandler` turns everything into RFC 9457
  Problem Details with a `code` field (plus `errors` for validation). Never build error bodies in controllers.
- **REST**: `@RequestMapping(ApiPaths.V1 + "/products")`, plural nouns, kebab-case paths, camelCase JSON,
  lists return `PageResponse` with `page`/`size`.
- **Money**: `NUMERIC(10,2)` <-> `BigDecimal`, currency INR. Never `double`.
- **Time**: `TIMESTAMPTZ` <-> `Instant`, stored in UTC.
- **Schema naming**: snake_case tables (plural) and columns, FKs named `<table>_id`, explicit constraint names
  (`pk_`, `fk_`, `uq_`, `ck_`, `idx_`).
- Keep the MVP minimal. Ask before adding a dependency.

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
Every feature goes through these steps, each a skill in `.claude/skills`:

1. `/write-intent <idea>` -> interviews you (questions, architecture options, edge cases), then writes the requirements file `docs/features/<NNN>-<slug>/intent.md` (user approves)
2. `/write-spec` -> `spec.md`: API contract, data model, errors and Given/When/Then acceptance criteria traced to every intent item (user approves)
3. `/write-plan` -> `plan.md`: the spec cut into small, ordered, independently testable blocks (B1, B2 ...) (user approves)
4. `/build-feature` -> loops **implement -> test -> review** per plan block using the **implementer**,
   **tester** and **reviewer** subagents (max 3 rounds per block, then asks you), runs a final full
   check, then pushes the branch and opens a GitHub PR

Don't write feature code without an approved plan.

## Secrets
- Never read, print or write secret files. The `block-secrets.sh` hook enforces this for every tool call:
  `.env*` (except `.env.example`), `application-local|prod|secret*.{properties,yml}`, `*.jks`, `*.p12`, `*.pfx`,
  `*.pem`, `*.key`, SSH keys, `~/.m2/settings.xml`, `settings-security.xml`, `.pgpass`, `.netrc`, cloud credentials,
  and `printenv`/`env`.
- Config reads secrets from environment variables (`${DB_PASSWORD}`); commit only `.env.example` with dummy values.

## Formatting (enforced by hooks and the build)
- Java and `pom.xml`: **Spotless** with google-java-format 1.28.0 (plugin 2.46.1) and sortPom, configured
  in `pom.xml` with pinned versions so every machine gives the same output. `spotless:check` runs in
  `verify`, so CI fails on unformatted code. Don't remove or loosen this plugin config.
- Other text files (`.sql`, `.yml`, `.properties`, `.sh`, `.json`, `.xml`, `.md`): LF line endings, no trailing
  whitespace (except Markdown), a single final newline. `.editorconfig` sets the same rules for IDEs.

## Hooks (`.claude/settings.json`, scripts in `.claude/hooks`)
| Hook | When | What it does |
|------|------|--------------|
| `block-secrets.sh` | before Read/Edit/Write/Grep/Glob/Bash | blocks access to secret files (see Secrets) |
| `protect-migrations.sh` | before Edit/Write | blocks edits to Flyway migrations already on `main` |
| `format-file.sh` | after Edit/Write | formats the changed file (Spotless for Java/pom, whitespace rules for text) |
| `format-and-compile.sh` | end of turn | if Java/pom changed: requires Spotless in `pom.xml`, runs `spotless:apply compile` |

The scripts are plain bash with no network access (on Windows they run through Git Bash); they use `jq` when
it is installed and fall back to `sed`. A failing hook exits 2 and its message goes back to Claude to fix.

## Git
- Branch per change, small PRs, Conventional Commit messages (`feat(catalog): ...`, `fix: ...`, `chore: ...`).
