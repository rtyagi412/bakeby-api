---
name: add-flyway-migration
description: Create a new Flyway schema migration for the Bakeby Postgres database. Use when adding or changing tables, columns, indexes or constraints.
---

# Add a Flyway migration

Migrations live in `src/main/resources/db/migration`. Applied migrations are immutable: a hook blocks
edits to any `V*.sql` that is already on `main`. To change existing schema, write a **new** migration.

## Steps
1. List existing files and pick the next number:
   `ls src/main/resources/db/migration` -> if the highest is `V007__...`, the new one is `V008__...`.
   Also check open branches/PRs aren't using that number if the user mentions parallel work.
2. Name it `V<NNN>__<snake_case_description>.sql` (two underscores), e.g. `V008__add_product_tags.sql`.
3. Write plain PostgreSQL. Follow these rules:
   - Tables plural snake_case; `id BIGINT GENERATED ALWAYS AS IDENTITY`.
   - Name every constraint: `CONSTRAINT pk_products PRIMARY KEY (id)`, `fk_<table>_<ref>`, `uq_<table>_<cols>`,
     `ck_<table>_<rule>`; indexes `idx_<table>_<cols>`.
   - Index every foreign key column.
   - Money `NUMERIC(10,2)` with a `CHECK (price >= 0)`; timestamps `TIMESTAMPTZ NOT NULL DEFAULT now()`.
   - Use `TEXT` + `CHECK` (or a lookup table) rather than Postgres `ENUM` types, so values can evolve.
   - `NOT NULL` by default; nullable only with a reason.
   - Add `created_at` / `updated_at` to tables customers or orders write to.
   - Adding a NOT NULL column to a populated table: add nullable, backfill, then `SET NOT NULL`, in one migration.
4. Update or add the matching JPA entity (see the `add-jpa-entity` skill). `ddl-auto=validate` will fail
   startup if they disagree.
5. Verify: `./mvnw -q test -Dtest='*Repository*Test'` or start the app against `docker compose` Postgres.
6. For non-trivial schema, ask the `db-schema-reviewer` subagent to review the migration.

## Template
```sql
-- V008__add_product_tags.sql
CREATE TABLE product_tags (
    id          BIGINT GENERATED ALWAYS AS IDENTITY,
    product_id  BIGINT       NOT NULL,
    tag         TEXT         NOT NULL,
    CONSTRAINT pk_product_tags PRIMARY KEY (id),
    CONSTRAINT fk_product_tags_product FOREIGN KEY (product_id) REFERENCES products (id) ON DELETE CASCADE,
    CONSTRAINT uq_product_tags_product_tag UNIQUE (product_id, tag)
);
CREATE INDEX idx_product_tags_product_id ON product_tags (product_id);
```

Seed/reference data goes in its own migration: use the `write-seed-data` skill.
