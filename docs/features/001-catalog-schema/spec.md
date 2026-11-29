# 001 Catalog schema and seed data: Spec

- **Status:** accepted
- **Date:** 2026-11-29
- **Intent:** [intent.md](./intent.md)

## 1. Flagged concerns
| ID | Severity | Concern | Affects | Decider |
|----|----------|---------|---------|---------|
| C-1 | medium | **Resolved 2026-11-29 (Rahul): accepted, this is a demo project only.** **Seed allergen and price data is invented.** The intent asks for "realistic" data "modelled on" Theobroma with "typical allergens". Nothing is sourced from their site, so product-to-allergen links and prices are plausible, not authoritative. If this catalog is ever shown to real customers, wrong allergen data is a food-safety risk. Provisional: the seed uses generic product names (no trademarked names), and the spec states the data is illustrative only. | 4 (seed), 10, AC-9, AC-16 | Repo owner (rtyagi412) |
| C-2 | low | **Resolved 2026-11-29 (Rahul): `product_allergens` follows the `data-schema` rule.** It has `id`, `created_at` and `updated_at`, with `uq_product_allergens_product_id_allergen_id` UNIQUE (`product_id`, `allergen_id`) instead of a composite primary key, so it can be mapped as an entity extending `BaseEntity`. These three columns are not "extra tables" in the intent's sense, they are the standard columns. | 4, AC-9, AC-19 | Repo owner (rtyagi412), owner of the `data-schema` skill |
| C-3 | low | **Resolved 2026-11-29 (Rahul): agreed.** **"Random number" image reference is interpreted, not literal.** Stored as `VARCHAR(100)` text (not a numeric type) so it can later hold a storage key or path without a column change. Seed values are fixed literals written into the migration, not `random()` at migrate time, because Flyway checksums and fresh databases must be reproducible. Not a URL, so the read API will need a later feature to turn the key into one. | 4, AC-15 | Product owner (Rahul) |
| C-4 | low | **Resolved 2026-11-29 (Rahul): add two columns.** A free-text `label` alone cannot be filtered or sorted by flavour or pack size. `variants` gets `flavour VARCHAR(60) NULL` and `piece_count INTEGER NULL`; `label` stays as the display text and part of the unique key. This goes slightly beyond the intent's "essentials" assumption, so `intent.md` is updated to list them. They stay plain columns on `variants`, not separate tables, as the intent requires. Still not modelled: size as a separate field (weight is `weight_grams`) and any SKU. The values are not forced to agree with `label` by the database; the seed keeps them consistent (AC-22). | 4, 5 | Product owner (Rahul) |
| C-5 | low | **Resolved 2026-11-29 (Rahul): accepted.** **Index-use proof is deferred.** `data-schema` asks tests to prove that each new query uses its index. This feature adds no queries, so the indexes below are justified by the foreign keys and by the slug and list lookups the next feature (catalog read APIs) will run. Index-use proof moves to that feature's spec. | 4, 8 | Repo owner (rtyagi412) |

No blockers. No two policies contradict each other. The earlier hotlinking concern is gone: the intent now stores placeholders, not Theobroma URLs.

## 2. Overview
This feature adds the catalog database and nothing else: seven Flyway schema migrations (`V001`..`V007`) and
seven seed migrations (`V010`..`V016`). The tables are `stores`, `categories`, `allergens`, `products`,
`variants`, `product_allergens` and `store_variant_stocks`. A fresh database comes up with 3 stores, 6 categories,
24 products with variants, 10 allergens and per-store stock, which the catalog read APIs (next feature) will read.
No Java code, endpoint, entity, repository or dependency changes. Flyway and the PostgreSQL driver are already in
`pom.xml`, and `src/main/resources/db/migration/` currently holds only `.gitkeep`.

## 3. API contract
None. This feature adds no endpoint (intent, Scope: Out). The read APIs that use slugs in URLs come in the next
feature, `catalog read APIs`.

## 4. Data model
All tables follow `data-schema`: snake_case plural names, `id BIGINT GENERATED ALWAYS AS IDENTITY`, `created_at` and
`updated_at` `TIMESTAMPTZ NOT NULL DEFAULT now()` on every table, named constraints on one line.
Text limits are the maximums a later request record will use for `@Size(max = n)`.

### stores
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_stores` |
| slug | VARCHAR(80) | NOT NULL | | `uq_stores_slug`, `ck_stores_slug_format` (`slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$'`) |
| name | VARCHAR(120) | NOT NULL | | `ck_stores_name_not_blank` (`length(btrim(name)) > 0`) |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

### categories (flat: no parent column)
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_categories` |
| slug | VARCHAR(80) | NOT NULL | | `uq_categories_slug`, `ck_categories_slug_format` |
| name | VARCHAR(80) | NOT NULL | | `ck_categories_name_not_blank` |
| description | VARCHAR(500) | NOT NULL | | |
| image_key | VARCHAR(100) | NOT NULL | | `ck_categories_image_key_not_blank` (`length(btrim(image_key)) > 0`) |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

### allergens
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_allergens` |
| name | VARCHAR(60) | NOT NULL | | `uq_allergens_name`, `ck_allergens_name_not_blank` |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

### products
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_products` |
| category_id | BIGINT | NOT NULL | | `fk_products_category_id` -> `categories (id)`, `idx_products_category_id` |
| slug | VARCHAR(120) | NOT NULL | | `uq_products_slug` (global, not per category), `ck_products_slug_format` |
| name | VARCHAR(120) | NOT NULL | | `ck_products_name_not_blank` |
| description | VARCHAR(1000) | NOT NULL | | |
| image_key | VARCHAR(100) | NOT NULL | | `ck_products_image_key_not_blank` |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

### variants (flat; price, unit, weight, flavour and piece count live here; `label` is the display text)
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_variants` |
| product_id | BIGINT | NOT NULL | | `fk_variants_product_id` -> `products (id)`; covered by the leading column of `uq_variants_product_id_label` |
| label | VARCHAR(80) | NOT NULL | | `uq_variants_product_id_label` UNIQUE (`product_id`, `label`), `ck_variants_label_not_blank`. Example: `Chocolate, 500 g` |
| price | NUMERIC(10,2) | NOT NULL | | `ck_variants_price` (`price >= 0`). INR |
| unit | VARCHAR(10) | NOT NULL | | `ck_variants_unit` (`unit IN ('PIECE','WEIGHT')`) |
| weight_grams | INTEGER | NULL | | `ck_variants_unit_weight`: `(unit = 'PIECE' AND weight_grams IS NULL) OR (unit = 'WEIGHT' AND weight_grams > 0)` |
| flavour | VARCHAR(60) | NULL | | `ck_variants_flavour_not_blank` (`flavour IS NULL OR length(btrim(flavour)) > 0`). NULL when the variant has no flavour (for example a plain loaf) |
| piece_count | INTEGER | NULL | | `ck_variants_piece_count` (`piece_count IS NULL OR piece_count > 0`). Number of pieces in the pack, for example 6 for "Box of 6" |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

### product_allergens (link between a product and an allergen)
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_product_allergens` |
| product_id | BIGINT | NOT NULL | | `fk_product_allergens_product_id` -> `products (id)`; covered by the leading column of `uq_product_allergens_product_id_allergen_id` |
| allergen_id | BIGINT | NOT NULL | | `fk_product_allergens_allergen_id` -> `allergens (id)`, `idx_product_allergens_allergen_id` |
| (key) | | | | `uq_product_allergens_product_id_allergen_id` UNIQUE (`product_id`, `allergen_id`) |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

### store_variant_stocks (one row per store and variant)
| Column | Type | Null | Default | Constraint / index |
|--------|------|------|---------|--------------------|
| id | BIGINT GENERATED ALWAYS AS IDENTITY | NOT NULL | | `pk_store_variant_stocks` |
| store_id | BIGINT | NOT NULL | | `fk_store_variant_stocks_store_id` -> `stores (id)`; covered by the leading column of `uq_store_variant_stocks_store_id_variant_id` |
| variant_id | BIGINT | NOT NULL | | `fk_store_variant_stocks_variant_id` -> `variants (id)`, `idx_store_variant_stocks_variant_id` |
| stock_count | INTEGER | NOT NULL | 0 | `ck_store_variant_stocks_stock_count` (`stock_count >= 0`) |
| (key) | | | | `uq_store_variant_stocks_store_id_variant_id` UNIQUE (`store_id`, `variant_id`) |
| created_at | TIMESTAMPTZ | NOT NULL | now() | |
| updated_at | TIMESTAMPTZ | NOT NULL | now() | |

There is no `available`, `enabled` or `is_active` column and no trigger: a variant is available in a store when
`stock_count > 0` (R-9).

- **Migrations** (one concern per file; DDL and seed data never mixed; foreign keys use default `NO ACTION`):
  | File | Content |
  |------|---------|
  | `V001__create_stores.sql` | `stores` |
  | `V002__create_categories.sql` | `categories` |
  | `V003__create_allergens.sql` | `allergens` |
  | `V004__create_products.sql` | `products` and `idx_products_category_id` |
  | `V005__create_variants.sql` | `variants` |
  | `V006__create_product_allergens.sql` | `product_allergens` and `idx_product_allergens_allergen_id` |
  | `V007__create_store_variant_stocks.sql` | `store_variant_stocks` and `idx_store_variant_stocks_variant_id` |
  | `V010__seed_stores.sql` | 3 stores |
  | `V011__seed_categories.sql` | 6 categories |
  | `V012__seed_allergens.sql` | 10 allergens |
  | `V013__seed_products.sql` | 24 products |
  | `V014__seed_product_allergens.sql` | product-allergen links |
  | `V015__seed_variants.sql` | variants |
  | `V016__seed_store_variant_stocks.sql` | stock per store and variant |

  `V008` and `V009` stay unused. Tables are created parent first, so every file runs on an empty database.
- **Seed data** (illustrative, see C-1). Rows are inserted with `INSERT ... VALUES` or `INSERT ... SELECT` and
  parents are resolved by natural key (`SELECT id FROM categories WHERE slug = '...'`), never by hard-coded id.
  No `id` column appears in any seed `INSERT`. No `random()` or other non-deterministic function is used.
  - **stores (3):** `faridabad-sector-88` "Faridabad Sector 88", `faridabad-sector-15` "Faridabad Sector 15",
    `faridabad-sector-10` "Faridabad Sector 10".
  - **categories (6):** `cakes`, `brownies`, `cookies`, `breads`, `savouries`, `desserts`. Each has a
    description and a fixed numeric-text `image_key` such as `'482915'`.
  - **allergens (10):** Gluten, Milk, Eggs, Soy, Peanuts, Almonds, Cashews, Walnuts, Sesame, Mustard.
  - **products (24):** 4 per category, generic names (no trademarked names), lowercase hyphenated slugs, a
    description and a fixed numeric-text `image_key`.
  - **variants:** 1 to 4 per product (about 55 in total). `PIECE` variants (for example a single brownie, a
    pack of 6 cookies) have `weight_grams` NULL and `piece_count` > 0 (1 for a single piece). `WEIGHT`
    variants (for example `Chocolate, 500 g`, `Chocolate, 1000 g`) have `weight_grams` > 0 and `piece_count`
    NULL. `flavour` is set (for example `Chocolate`) where the label names a flavour and NULL otherwise, and
    each non-null `flavour` appears in its `label`. Prices are INR, between 1.00 and 5000.00.
  - **product_allergens:** each of the 10 allergens is linked to at least one product, most baked products carry
    Gluten and Milk or Eggs, and at least 2 products carry none.
  - **store_variant_stocks:** one row for every (store, variant) pair, counts from 0 to 40. The counts differ
    between stores and between variants: at least one variant has different counts in two stores, at least one
    variant has 0 in one store and more than 0 in another, and at least one variant has 0 in all three stores.
- **Existing data impact:** none. There are no migrations and no tables today. The only change outside
  `src/main/resources/db/migration/` is new test code (section 8).

## 5. Behaviour and business rules
- **Slugs** (R-7): unique, lowercase, hyphenated. The database enforces it with `uq_*_slug` and
  `ck_*_slug_format`. A duplicate raises `DataIntegrityViolationException`, which `GlobalExceptionHandler` turns
  into a 409 when a write API exists later.
- **Allergens at product level only** (R-8): the only link is `product_allergens (product_id, allergen_id)`.
  No allergen column exists on `variants`.
- **Availability** (R-9): derived by the read API as `stock_count > 0`. A missing `store_variant_stocks` row also
  means not available; the seed creates a row for every pair, so none is missing.
- **Price per variant** (R-10): `variants.price` is the only price column. `products` has no price.
- **Sold by unit** (R-11): `unit = 'PIECE'` means `weight_grams` is NULL. `unit = 'WEIGHT'` means `weight_grams`
  is a positive whole number of grams. `ck_variants_unit_weight` enforces the pair.
- **Flavour and pack size** (R-10): `flavour` and `piece_count` are optional columns on the variant. The
  database only checks that they are not blank / positive when present; `label` remains the text shown to the
  customer.
- **Image reference** (R-13): `image_key` is required and non-blank on `categories` and `products`, an opaque
  text key. Stores, variants and allergens have no image column.
- **No states or transitions.** No trigger, no generated column, no stored availability.

## 6. Edge cases and error handling
| Req | Situation | System behaviour | Response |
|-----|-----------|------------------|----------|
| R-7 | Insert a store, category or product with an existing slug | Unique constraint rejects the row | Database error (unique violation); no API yet |
| R-7 | Slug with uppercase, spaces, underscores or leading/trailing hyphen | `ck_*_slug_format` rejects the row | Database error (check violation) |
| R-13 | `image_key` NULL, empty or only spaces on a category or product | `NOT NULL` or `ck_*_image_key_not_blank` rejects the row | Database error |
| R-11 | `unit = 'WEIGHT'` with `weight_grams` NULL or 0 | `ck_variants_unit_weight` rejects the row | Database error |
| R-11 | `unit = 'PIECE'` with a `weight_grams` value | `ck_variants_unit_weight` rejects the row | Database error |
| R-11 | `unit` other than `PIECE` or `WEIGHT` | `ck_variants_unit` rejects the row | Database error |
| R-10 | `piece_count` of 0 or negative, or a blank `flavour` | `ck_variants_piece_count` or `ck_variants_flavour_not_blank` rejects the row | Database error |
| R-10 | Negative `price` | `ck_variants_price` rejects the row | Database error |
| R-9 | Negative `stock_count` | `ck_store_variant_stocks_stock_count` rejects the row | Database error |
| R-9 | Second stock row for the same store and variant | `uq_store_variant_stocks_store_id_variant_id` rejects it | Database error |
| R-8 | Same allergen linked twice to a product | `uq_product_allergens_product_id_allergen_id` rejects it | Database error |
| R-4 | Variant, product or link pointing at a missing parent | The foreign key rejects the row | Database error |
| R-4 | Delete a category or product that still has children | `NO ACTION` foreign keys reject the delete | Database error |
| R-14 | Seed run twice on the same database | Flyway runs each version once; seeds are never re-run | None |
| R-14 | A seed file is edited after it ran | Flyway checksum validation fails at startup. Fix by adding a new migration. | Startup failure |

## 7. Policy and non-functional compliance
| Policy / requirement | Source | How the spec meets it |
|----------------------|--------|-----------------------|
| Migration file names `V<NNN>__<snake_case>.sql`, next free number, seeds from `V010__seed_stores.sql` | CLAUDE.md, `data-schema` | Section 4 list, `V001`..`V007` then `V010`..`V016` |
| One concern per file, no DDL mixed with seed data | `data-schema` | Separate schema and seed files; one table per file |
| Plural snake_case tables, FKs `<table>_id`, named constraints `pk_ fk_ uq_ ck_ idx_`, one per line | CLAUDE.md, `data-schema` | Section 4; every constraint is named and written on a single line; all names under PostgreSQL's 63-character limit |
| Money `NUMERIC(10,2)` with `CHECK (price >= 0)` | `data-schema` | `variants.price` |
| Time `TIMESTAMPTZ` | `data-schema` | `created_at`, `updated_at` |
| Text `VARCHAR(n)`, slugs lowercase and unique | `data-schema` | Section 4 limits and `uq_*_slug` |
| Enumerated values as `VARCHAR` plus `CHECK`, no PostgreSQL ENUM | `data-schema` | `variants.unit` with `ck_variants_unit` |
| An index on every FK and on columns used for lookups | `data-schema` | `idx_products_category_id`, `idx_product_allergens_allergen_id`, `idx_store_variant_stocks_variant_id`; the other FKs are covered by a unique constraint with that column first |
| Seed: catalog reference data only, ids resolved by natural key, no hard-coded ids | `data-schema` | Section 4 seed rules; no customers, passwords or personal data |
| `ddl-auto` stays `validate` | CLAUDE.md, intent | `application.yml` unchanged |
| No new dependency, no admin or write API, MVP minimal | CLAUDE.md, intent | No `pom.xml` or Java change |
| Build order: catalog schema, then seed data, then read APIs | CLAUDE.md | This feature is steps 1 and 2 |
| No secrets, no personal data | CLAUDE.md, Security | Seed holds only fictional catalog data and placeholder image keys |
| Auth on every endpoint | Security | Not applicable: no endpoint |

## 8. Acceptance criteria
Tests use `@DataJpaTest` with Testcontainers PostgreSQL (no H2), `@AutoConfigureTestDatabase(replace = NONE)`, and
`JdbcTemplate` for SQL, because no entities exist yet. Test class names mirror the package, under
`src/test/java/com/bakeby/`.

- **AC-1** (R-1, R-16) Given an empty PostgreSQL database, when Flyway runs all migrations, then it finishes
  without error and exactly these tables exist in `public` besides `flyway_schema_history`: `stores`,
  `categories`, `allergens`, `products`, `variants`, `product_allergens`, `store_variant_stocks`.
- **AC-2** (R-16) Given the migrations, when `bash scripts/check-schema-rules.sh` runs, then it ends with `OK`.
- **AC-3** (R-16) Given the migrated database, when the Spring context starts with `ddl-auto: validate`, then it
  starts without a schema-validation error.
- **AC-4** (R-2, R-17) Given the seeded database, when stores are read, then there are exactly 3, with
  (`faridabad-sector-88`, "Faridabad Sector 88"), (`faridabad-sector-15`, "Faridabad Sector 15") and
  (`faridabad-sector-10`, "Faridabad Sector 10").
- **AC-5** (R-7) Given the seeded database, when a row is inserted into `stores`, `categories` or `products` with
  an existing slug, or with a slug such as `Bad Slug`, then the insert fails with a unique or check violation.
- **AC-6** (R-3) Given the seeded database, when categories are read, then there are 5 or 6 (6 as seeded), and
  `categories` has no column referring to another category (no `parent_id`).
- **AC-7** (R-4) Given the seeded database, when products are read, then there are between 20 and 30 (24 as
  seeded), every product has a category, every category has at least one product, and every product has at
  least one variant.
- **AC-8** (R-5) Given the seeded database, when allergens are read, then there are 10 with distinct names, and
  inserting a duplicate name fails.
- **AC-9** (R-8, R-12) Given the seeded database, when `product_allergens` is read, then it links products to
  allergens only (no `variant_id` column anywhere in the catalog), every allergen is linked to at least one
  product, at least 2 products have no allergen, and linking the same pair twice fails with a unique violation.
- **AC-10** (R-9) Given the migrated database, when `store_variant_stocks` is inspected, then it has no
  availability or enabled column and no trigger, a negative `stock_count` is rejected, and a second row for the
  same store and variant is rejected.
- **AC-11** (R-6, R-9) Given the seeded database, when stock is read, then every (store, variant) pair has
  exactly one row, at least one variant has different counts in two stores, at least one variant has 0 in one
  store and more than 0 in another, and at least one variant has 0 in all three stores.
- **AC-12** (R-10) Given the migrated database, when `variants` is inspected, then `price` is `NUMERIC(10,2)`,
  `products` has no price column, a negative price is rejected, and two variants with the same
  (`product_id`, `label`) are rejected.
- **AC-13** (R-11) Given the migrated database, when variants are inserted, then `unit = 'WEIGHT'` with NULL or
  0 `weight_grams`, `unit = 'PIECE'` with a weight, and any other `unit` are each rejected; and the seed has at
  least one `PIECE` and one `WEIGHT` variant.
- **AC-14** (R-10) Given the seeded database, when variants are counted per product, then at least 5 products
  have 2 or more variants whose labels differ.
- **AC-15** (R-13) Given the migrated database, when a category or product is inserted with `image_key` NULL, `''`
  or `'   '`, then the insert fails; and every seeded category and product has a non-blank, digits-only
  `image_key`; and `stores`, `variants` and `allergens` have no image column.
- **AC-16** (R-12) Given the seeded database, when variant prices are read, then each is between 1.00 and
  5000.00.
- **AC-17** (R-14) Given the migration folder, then the seed files are exactly `V010__seed_stores.sql` to
  `V016__seed_store_variant_stocks.sql` as listed in section 4, none contains `CREATE`, `ALTER` or `DROP`, and no
  seed `INSERT` lists an `id` column.
- **AC-18** (R-15, R-16) Given the change set, then `pom.xml` is unchanged and no `.java` file under
  `src/main` is added or changed.
- **AC-19** (R-16) Given the migrated database, when columns are inspected, then every table has an identity `id`
  and `created_at` and `updated_at` of type `timestamp with time zone`, NOT NULL, default `now()`.
- **AC-20** (R-4) Given the migrated database, when a variant, product, link or stock row refers to a missing
  parent, or a category or product that has children is deleted, then the statement fails with a foreign-key
  violation.
- **AC-22** (R-10, R-11) Given the migrated database, when variants are inserted, then `piece_count` of 0 or -1
  and a `flavour` of `''` or `'   '` are rejected, and NULL is accepted for both; and in the seed every `PIECE`
  variant has `piece_count` > 0, every `WEIGHT` variant has `piece_count` NULL, at least 5 variants have a
  non-null `flavour`, and each non-null `flavour` appears in its `label` (case-insensitive).
- **AC-21** (R-14) Given an empty database, when the application starts, then it comes up with the seeded catalog
  present, and a second start applies no migration.

Verification for the build: `./mvnw verify` ends with `BUILD SUCCESS`, `./mvnw spotless:check` is clean, and
`bash scripts/check-api-rules.sh` and `bash scripts/check-schema-rules.sh` end with `OK`. There is no endpoint to
call, so the "run the app and call it" check does not apply.

## 9. Traceability
| Req | Intent source | Spec section | Acceptance criteria |
|-----|---------------|--------------|---------------------|
| R-1 | Proposed outcome: "Flyway migrations create the catalog tables... These are the only tables; nothing extra." | 2, 4 | AC-1 |
| R-2 | Proposed outcome: "3 stores, named sector-wise" | 4 (stores, seed) | AC-4 |
| R-3 | Proposed outcome: "5 to 6 categories, in a flat structure" | 4 (categories, seed) | AC-6, AC-7 |
| R-4 | Proposed outcome: "20 to 30 products, each with variants" | 4 (products, variants, seed) | AC-7, AC-20 |
| R-5 | Proposed outcome: "about 10 allergens" | 4 (allergens, seed) | AC-8 |
| R-6 | Proposed outcome: "stock counts that differ from store to store and variant to variant" | 4 (stock, seed) | AC-11 |
| R-7 | Rules: "Stores, categories and products have a slug" | 4, 5, 6 | AC-4, AC-5 |
| R-8 | Rules: "Allergens are linked at product level only" | 4, 5 | AC-9 |
| R-9 | Rules: "Each store has its own stock count per variant... available when its count is greater than 0... Nothing is stored or triggered" | 4, 5 | AC-10, AC-11 |
| R-10 | Rules: "Variants are kept, in a flat structure. The price is per variant. Flavour is part of the variant" | 4, 5, C-4 | AC-12, AC-14, AC-22 |
| R-11 | Rules: "Each variant is sold by unit: per piece or by weight. Weight is stored in grams." | 4, 5, 6 | AC-13, AC-22 |
| R-12 | Proposed outcome: "The seed data is realistic... INR prices and typical allergens" | 4 (seed), C-1 | AC-9, AC-16 |
| R-13 | Proposed outcome: "Every product and every category must have an image reference (required, never empty)... placeholder... bind later" | 4, 5, C-3 | AC-15 |
| R-14 | Proposed outcome: "seed data lives in migrations (starting with `V010__seed_stores.sql`)... a fresh database comes up with a usable catalog" | 4 (migrations, seed) | AC-17, AC-21 |
| R-15 | Scope: Out: "JPA entities, repositories, controllers or any API... image upload, hosting or storage binding" | 2, 3, 10 | AC-18 |
| R-16 | Constraints: naming, money, time, `ddl-auto`, no new dependency | 4, 7 | AC-1, AC-2, AC-3, AC-12, AC-18, AC-19 |
| R-17 | Assumptions: "All three stores are in Faridabad"; "Table columns are limited to the essentials" | 4 | AC-4, AC-15 |

## 10. Non-goals
- No JPA entities, repositories, services, mappers, controllers or endpoints.
- No admin users, roles, write API or authentication.
- No customer, cart, order or checkout tables.
- No image upload, hosting, storage binding or image URL; `image_key` stays an opaque placeholder.
- No images for stores, variants or allergens, and no opening hours, address, veg flag, category order or
  sort column. No SKU, size or other variant attribute beyond `label`, `price`, `unit`, `weight_grams`,
  `flavour` and `piece_count`.
- No stored availability flag, trigger or view; no stock history or reservation.
- No nested categories, no separate flavour table, no allergen links on variants.
- No new dependency and no change to `application.yml` or `pom.xml`.
- No index-use (`EXPLAIN`) tests; they belong to the read-API feature (C-5).

## 11. Open questions from the intent
| Question (from intent.md) | Status | Answer / owner |
|---------------------------|--------|----------------|
| "None left from the interview. The spec should confirm the exact columns." | answered | Exact columns are in section 4. Decisions made with Rahul during the spec: unit model is `unit` plus `weight_grams`; stock table is `store_variant_stocks`; seeds are one file per table (`V010`..`V016`). Rahul also decided earlier that `image_key` is required on products and categories. |
