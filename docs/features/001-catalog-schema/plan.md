# Plan: Catalog schema and seed data (from intent.md 2026-11-29)

- **Status:** accepted
- **Spec:** [spec.md](./spec.md) · **Intent:** [intent.md](./intent.md)
- **Branch:** `feat/001-catalog-schema`

## Files that change
All new unless marked. No Java under `src/main`, no `pom.xml`, no `application.yml` change (AC-18).

Migrations, `src/main/resources/db/migration/` (the existing `.gitkeep` stays):
- `V001__create_stores.sql`, `V002__create_categories.sql`, `V003__create_allergens.sql`,
  `V004__create_products.sql`, `V005__create_variants.sql`, `V006__create_product_allergens.sql`,
  `V007__create_store_variant_stocks.sql`
- `V010__seed_stores.sql`, `V011__seed_categories.sql`, `V012__seed_allergens.sql`, `V013__seed_products.sql`,
  `V014__seed_product_allergens.sql`, `V015__seed_variants.sql`, `V016__seed_store_variant_stocks.sql`

Tests, `src/test/java/com/bakeby/`:
- `support/PostgresContainerConfig.java`: shared `@TestConfiguration` with a `@ServiceConnection`
  `PostgreSQLContainer("postgres:18-alpine")`, same setup as the inner config in `BakebyApplicationTests`
- `admin/CatalogSchemaTest.java`: structure and constraint tests, `@DataJpaTest` + Testcontainers
- `admin/CatalogSeedTest.java`: seed content tests, same setup
- `admin/MigrationFilesTest.java`: file-level checks on the migration folder (AC-17)
- `BakebyApplicationTests.java`: unchanged, run as proof of AC-3

Docs: `docs/features/001-catalog-schema/plan.md` (this file). Do not stage the unrelated `mvnw.cmd` change.

## Order of work
| # | Block | Covers | Depends on | Status |
|---|-------|--------|------------|--------|
| B1 | All seven catalog tables, with constraint tests | AC-1, AC-2, AC-3, AC-10, AC-12, AC-19, AC-20 | - | todo |
| B2 | Seed stores, categories, allergens | AC-4, AC-6, AC-8 | B1 | todo |
| B3 | Seed products and product-allergen links | AC-5, AC-9, AC-15 | B2 | todo |
| B4 | Seed variants | AC-7, AC-13, AC-14, AC-16, AC-22 | B3 | todo |
| B5 | Seed stock, then whole-feature checks | AC-11, AC-17, AC-18, AC-21 | B4 | todo |

Each block ends green: `./mvnw verify`, `bash scripts/check-schema-rules.sh` ends with `OK`. Seeds are split by
table, so a block never needs data from a later one. Tests insert their own fixture rows with slugs starting
`test-`, so they pass both before and after seed data exists. Tests use `JdbcTemplate`, no entities exist.

---

### B1 All seven catalog tables, with constraint tests
**Goal:** A fresh database migrates to the seven empty catalog tables with every constraint and index in spec section 4.
**Covers:** AC-1, AC-2, AC-3, AC-10, AC-12, AC-19, AC-20 (R-1, R-9, R-10, R-16)
**Depends on:** none

**Tests**
| Test | Type | Proves |
|------|------|--------|
| `CatalogSchemaTest.createsExactlyTheSevenCatalogTables` | `@DataJpaTest` + Testcontainers, `information_schema` | AC-1 |
| `CatalogSchemaTest.everyTableHasIdentityIdAndTimestamptzAuditColumns` | same | AC-19 |
| `CatalogSchemaTest.stockTableHasNoAvailabilityColumnOrTrigger` | same, `information_schema.columns` + `pg_trigger` | AC-10 |
| `CatalogSchemaTest.negativeStockCountIsRejected`, `duplicateStoreVariantStockIsRejected` | same, insert with fixture rows | AC-10 |
| `CatalogSchemaTest.variantPriceIsNumeric102AndProductsHaveNoPrice` | same | AC-12 |
| `CatalogSchemaTest.negativePriceIsRejected`, `duplicateProductLabelIsRejected` | same | AC-12 |
| `CatalogSchemaTest.variantProductMustExist`, `productLinkAndStockParentsMustExist`, `categoryWithProductsCannotBeDeleted`, `productWithVariantsCannotBeDeleted` | same | AC-20 |
| `BakebyApplicationTests.contextLoads` (existing) | `@SpringBootTest` + Testcontainers, `ddl-auto: validate` | AC-3 |
| `bash scripts/check-schema-rules.sh` | script, ends with `OK` | AC-2 |

**Changes**
- `V001`..`V007`: DDL exactly as spec section 4. `V001` stores, `V002` categories, `V003` allergens, `V004`
  products (+ `idx_products_category_id`), `V005` variants, `V006` product_allergens (+
  `idx_product_allergens_allergen_id`), `V007` store_variant_stocks (+ `idx_store_variant_stocks_variant_id`).
- Style per `data-schema`: one constraint per line, each named (`pk_ fk_ uq_ ck_`), `GENERATED ALWAYS AS IDENTITY`,
  `created_at`/`updated_at TIMESTAMPTZ NOT NULL DEFAULT now()`. Slug format check is
  `CHECK (slug ~ '^[a-z0-9]+(-[a-z0-9]+)*$')`. Foreign keys have no `ON DELETE`.
- `PostgresContainerConfig` and `CatalogSchemaTest`. Each negative test has one failing statement, asserted with
  `assertThrows(DataIntegrityViolationException.class, ...)`, because a failed statement aborts the Postgres
  transaction.
- Imports: Spring Boot 4 moved the test annotations into new packages (for example
  `@DataJpaTest`, `@AutoConfigureTestDatabase`). Take them from the starters already on the classpath
  (`spring-boot-starter-data-jpa-test`); do not add a dependency.

**Done when**
- [ ] Tests above written and passing
- [ ] `bash scripts/check-schema-rules.sh` ends with `OK`
- [ ] `./mvnw spotless:check` clean, `./mvnw verify` green

---

### B2 Seed stores, categories, allergens
**Goal:** A fresh database has the 3 stores, 6 categories and 10 allergens.
**Covers:** AC-4, AC-6, AC-8 (R-2, R-3, R-5, R-7, R-17)
**Depends on:** B1

**Tests**
| Test | Type | Proves |
|------|------|--------|
| `CatalogSeedTest.seedsThreeFaridabadStores` | `@DataJpaTest` + Testcontainers | AC-4 |
| `CatalogSeedTest.seedsSixFlatCategories` (count 5..6, no column named like `parent%`) | same | AC-6 |
| `CatalogSeedTest.seedsTenDistinctAllergensAndRejectsDuplicateName` | same | AC-8 |

**Changes**
- `V010__seed_stores.sql`: `faridabad-sector-88` / "Faridabad Sector 88", `faridabad-sector-15` / "Faridabad Sector 15",
  `faridabad-sector-10` / "Faridabad Sector 10".
- `V011__seed_categories.sql`: `cakes` "Cakes", `brownies` "Brownies", `cookies` "Cookies", `breads` "Breads",
  `savouries` "Savouries", `desserts` "Desserts". Each has a one-line description (max 500) and a distinct
  6-digit numeric-text `image_key`.
- `V012__seed_allergens.sql`: Gluten, Milk, Eggs, Soy, Peanuts, Almonds, Cashews, Walnuts, Sesame, Mustard.
- Seed rules for every seed file: no `id` column in the `INSERT`, no `random()`, parents resolved by slug, no
  words the schema script scans for in text (see Risks), apostrophes doubled.

**Done when**
- [ ] Tests above written and passing
- [ ] `bash scripts/check-schema-rules.sh` ends with `OK`; `./mvnw verify` green

---

### B3 Seed products and product-allergen links
**Goal:** 24 products, each with a category and image key, linked to their allergens.
**Covers:** AC-5, AC-9, AC-15 (R-7, R-8, R-12, R-13)
**Depends on:** B2

**Tests**
| Test | Type | Proves |
|------|------|--------|
| `CatalogSeedTest.duplicateOrMalformedSlugIsRejectedOnStoresCategoriesProducts` (parameterised: existing seeded slug, `Bad Slug`) | `@DataJpaTest` + Testcontainers | AC-5 |
| `CatalogSeedTest.everyAllergenIsLinkedAtLeastOnceAndTwoProductsHaveNone` | same | AC-9 |
| `CatalogSeedTest.linkingSameAllergenTwiceIsRejected` | same | AC-9 |
| `CatalogSeedTest.noVariantIdColumnAnywhereInTheCatalog` | same, `information_schema` | AC-9 |
| `CatalogSeedTest.categoryAndProductImageKeysAreRequiredNonBlankAndDigitsOnly` (insert NULL, `''`, `'   '` rejected; seeded rows match `^[0-9]+$`) | same | AC-15 |
| `CatalogSeedTest.onlyCategoriesAndProductsHaveAnImageColumn` | same | AC-15 |

**Changes**
- `V013__seed_products.sql`: the 24 products in "Seed catalog" below (slug, name, category by slug, a one-sentence
  description of at most 1000 characters, a distinct 6-digit numeric-text `image_key`).
- `V014__seed_product_allergens.sql`: links from the "Allergens" column below, resolved by product slug and allergen
  name.

**Done when**
- [ ] Tests above written and passing
- [ ] `bash scripts/check-schema-rules.sh` ends with `OK`; `./mvnw verify` green

---

### B4 Seed variants
**Goal:** 56 variants with price, unit, weight or piece count and flavour, so every product can be sold.
**Covers:** AC-7, AC-13, AC-14, AC-16, AC-22 (R-4, R-10, R-11, R-12)
**Depends on:** B3

**Tests**
| Test | Type | Proves |
|------|------|--------|
| `CatalogSeedTest.seedsTwentyFourProductsEachInACategoryWithAVariant` (20..30 products, every category has a product) | `@DataJpaTest` + Testcontainers | AC-7 |
| `CatalogSchemaTest.weightVariantNeedsPositiveGramsAndPieceVariantNoGrams`, `unknownUnitIsRejected` | same | AC-13 |
| `CatalogSeedTest.seedHasBothPieceAndWeightVariants` | same | AC-13 |
| `CatalogSeedTest.atLeastFiveProductsHaveSeveralVariants` | same | AC-14 |
| `CatalogSeedTest.variantPricesAreBetween1And5000` | same | AC-16 |
| `CatalogSchemaTest.zeroOrNegativePieceCountAndBlankFlavourAreRejectedNullAccepted` | same | AC-22 |
| `CatalogSeedTest.pieceVariantsHavePieceCountWeightVariantsHaveNone`, `flavourAppearsInLabel` (>= 5 non-null flavours, case-insensitive) | same | AC-22 |

**Changes**
- `V015__seed_variants.sql`: the 56 variants in "Seed catalog" below, in that order, product resolved by slug.
  `WEIGHT` rows set `weight_grams`, leave `piece_count` NULL; `PIECE` rows leave `weight_grams` NULL and set
  `piece_count`. Prices are INR with two decimals.

**Done when**
- [ ] Tests above written and passing
- [ ] `bash scripts/check-schema-rules.sh` ends with `OK`; `./mvnw verify` green

---

### B5 Seed stock, then whole-feature checks
**Goal:** Every variant has a stock row in every store, and the whole feature is proven end to end.
**Covers:** AC-11, AC-17, AC-18, AC-21 (R-6, R-14, R-15, R-16)
**Depends on:** B4

**Tests**
| Test | Type | Proves |
|------|------|--------|
| `CatalogSeedTest.everyStoreVariantPairHasExactlyOneStockRow` (row count = stores x variants = 168) | `@DataJpaTest` + Testcontainers | AC-11 |
| `CatalogSeedTest.stockDiffersAcrossStoresAndSomeVariantsAreOutOfStock` (differs in two stores; 0 in one store and > 0 in another; 0 in all three) | same | AC-11 |
| `MigrationFilesTest.seedFilesAreV010ToV016WithoutDdlOrIdColumns` | JUnit, reads `db/migration` from the classpath | AC-17 |
| `CatalogSeedTest.secondMigrateRunExecutesNothing` (inject `Flyway`, `migrate().migrationsExecuted == 0`) | same as above | AC-21 |
| `CatalogSeedTest.seededCatalogIsPresentAfterStartup` (count rows) | same | AC-21 |
| `git diff --stat main -- pom.xml src/main/java src/main/resources/application.yml` prints nothing | shell check | AC-18 |

**Changes**
- `V016__seed_store_variant_stocks.sql`: one `INSERT ... SELECT ... FROM (VALUES (store_slug, product_slug, label, count), ...) x
  JOIN stores / products / variants` with 168 literal rows. Counts use a fixed rule, written out as literals:
  with `v` the 1-based position of the variant in the "Seed catalog" list and `s` the store (88 = 1, 15 = 2,
  10 = 3), `count = (7*v + 13*s) mod 41` (so 0..40). Two overrides: `chocolate-truffle-cake` "Chocolate, 1000 g" is 0 in
  all three stores; `walnut-brownie` "Walnut, box of 6" is 0 in `faridabad-sector-10`. Generate the literals with
  a throwaway script outside the repo; commit only the SQL.

**Done when**
- [ ] Tests above written and passing
- [ ] `./mvnw verify` ends with `BUILD SUCCESS`; `./mvnw spotless:check` clean
- [ ] `bash scripts/check-api-rules.sh` and `bash scripts/check-schema-rules.sh` end with `OK`
- [ ] The `git diff` check for AC-18 prints nothing
- [ ] Every spec AC maps to a passing test or check (Coverage check below)

---

## Seed catalog (used by B3, B4, B5)
Category order: cakes, brownies, cookies, breads, savouries, desserts. Variant position `v` is the order of the
rows below. `W` = unit `WEIGHT` (number = `weight_grams`), `P` = unit `PIECE` (number = `piece_count`).
Flavour column is the `flavour` value, `-` means NULL.

| # | Product slug / name | Allergens | Variants: label, unit, price INR, flavour |
|---|---------------------|-----------|-------------------------------------------|
| 1 | `chocolate-truffle-cake` Chocolate Truffle Cake | Gluten, Milk, Eggs | "Chocolate, 250 g" W250 350 Chocolate; "Chocolate, 500 g" W500 650 Chocolate; "Chocolate, 1000 g" W1000 1200 Chocolate |
| 2 | `red-velvet-cake` Red Velvet Cake | Gluten, Milk, Eggs | "Red Velvet, 250 g" W250 380; "Red Velvet, 500 g" W500 700; "Red Velvet, 1000 g" W1000 1300 (flavour Red Velvet) |
| 3 | `fresh-cream-cake` Fresh Cream Cake | Gluten, Milk, Eggs, Cashews | "Pineapple, 500 g" W500 550 Pineapple; "Black Forest, 500 g" W500 620 Black Forest; "Butterscotch, 500 g" W500 600 Butterscotch |
| 4 | `lemon-tea-cake` Lemon Tea Cake | Gluten, Milk, Eggs | "Lemon, 250 g" W250 280 Lemon; "Lemon, 500 g" W500 520 Lemon |
| 5 | `classic-fudge-brownie` Classic Fudge Brownie | Gluten, Milk, Eggs, Soy | "Single piece" P1 120 -; "Box of 6" P6 650 - |
| 6 | `walnut-brownie` Walnut Brownie | Gluten, Milk, Eggs, Walnuts | "Walnut, single piece" P1 140 Walnut; "Walnut, box of 6" P6 760 Walnut |
| 7 | `peanut-butter-brownie` Peanut Butter Brownie | Gluten, Milk, Eggs, Peanuts | "Single piece" P1 150 -; "Box of 4" P4 560 - |
| 8 | `eggless-brownie` Eggless Brownie | Gluten, Milk, Soy | "Single piece" P1 130 -; "Box of 6" P6 700 - |
| 9 | `chocolate-chip-cookies` Chocolate Chip Cookies | Gluten, Milk, Eggs, Soy | "Pack of 6" P6 240 -; "Pack of 12" P12 450 -; "Pack of 24" P24 860 - |
| 10 | `oatmeal-raisin-cookies` Oatmeal Raisin Cookies | Gluten, Milk, Eggs | "Pack of 6" P6 220 -; "Pack of 12" P12 420 -; "Pack of 24" P24 800 - |
| 11 | `almond-biscotti` Almond Biscotti | Gluten, Eggs, Almonds | "Almond, 200 g" W200 260 Almond; "Almond, 400 g" W400 480 Almond; "Almond, 800 g" W800 900 Almond |
| 12 | `cashew-butter-cookies` Cashew Butter Cookies | Gluten, Milk, Cashews | "Cashew, 250 g" W250 320 Cashew; "Cashew, 500 g" W500 600 Cashew |
| 13 | `sourdough-loaf` Sourdough Loaf | Gluten | "Plain, 400 g" W400 180 -; "Plain, 800 g" W800 330 - |
| 14 | `multigrain-bread` Multigrain Bread | Gluten, Sesame | "400 g" W400 140 -; "800 g" W800 260 - |
| 15 | `garlic-bread` Garlic Bread | Gluten, Milk | "Half loaf" P1 90 -; "Whole loaf" P1 150 - |
| 16 | `milk-bread-buns` Milk Bread Buns | Gluten, Milk, Eggs | "Pack of 4" P4 90 -; "Pack of 8" P8 170 - |
| 17 | `vegetable-puff` Vegetable Puff | Gluten, Milk | "Single piece" P1 60 -; "Box of 4" P4 220 - |
| 18 | `paneer-tikka-puff` Paneer Tikka Puff | Gluten, Milk, Mustard | "Single piece" P1 80 -; "Box of 4" P4 300 - |
| 19 | `cheese-croissant` Cheese Croissant | Gluten, Milk, Eggs | "Single piece" P1 110 -; "Box of 4" P4 420 - |
| 20 | `roasted-makhana` Roasted Makhana | none | "Peri Peri, 100 g" W100 150 Peri Peri; "Salted, 100 g" W100 140 Salted; "Cheese, 100 g" W100 160 Cheese; "Peri Peri, 250 g" W250 340 Peri Peri |
| 21 | `classic-cheesecake` Classic Cheesecake | Gluten, Milk, Eggs | "Blueberry, slice" P1 250 Blueberry; "Classic, slice" P1 220 -; "Box of 4 slices" P4 840 - |
| 22 | `tiramisu-cup` Tiramisu Cup | Gluten, Milk, Eggs | "Cup" P1 190 -; "Box of 4 cups" P4 720 - |
| 23 | `chocolate-mousse-jar` Chocolate Mousse Jar | Milk, Soy | "Jar" P1 160 -; "Box of 4 jars" P4 600 - |
| 24 | `fresh-fruit-cup` Fresh Fruit Cup | none | "Cup" P1 120 - |

Categories: 1-4 cakes, 5-8 brownies, 9-12 cookies, 13-16 breads, 17-20 savouries, 21-24 desserts.
Totals: 24 products, 56 variants, all 10 allergens used, 2 products with no allergen (20, 24).
Product names are generic, not Theobroma names (spec C-1).

## Risks
- **Riskiest step: the seed files (B3 to B5).** Once merged to `main` a migration is never edited (hook blocks it,
  Flyway checksum would fail), so a wrong seed needs a new migration. Reduced by: each seed block ships with count
  and rule tests, the full catalog is written down above, and review happens before the PR merges.
- **Silent row loss in `V016`.** The `JOIN`s drop a row if a slug or label has a typo, with no error. Reduced by
  the AC-11 test asserting exactly 168 rows (stores x variants) and the AC-7 / AC-9 counts for the other seeds.
- **The schema script scans seed text, too.** It flags the words REAL, FLOAT, DOUBLE PRECISION, TIMESTAMP, TRUNCATE,
  UNIQUE, CHECK, REFERENCES, PRIMARY KEY, and `DROP TABLE`, and treats `--` as a comment start. AC-17 also bans
  CREATE, ALTER and DROP in seed files. Descriptions must avoid those words (write "authentic", not "real") and
  contain no `--`. `bash scripts/check-schema-rules.sh` runs after every block.
- **A failed SQL statement aborts the test transaction in PostgreSQL.** Each negative test holds one failing statement
  (parameterised tests for variations), otherwise later statements fail with a misleading error.
- **AC-3 proves little today.** With no entities, `ddl-auto: validate` has nothing to compare. The real mapping proof
  comes with the entities in the next feature. It still catches a migration that fails to apply.
- **Spring Boot 4 test packages differ from Boot 3.** Look up the right imports for `@DataJpaTest` and
  `@AutoConfigureTestDatabase` in the starters already present; adding a dependency is out of scope.
- **Breaks nothing existing:** no tables, endpoints or data exist yet, and `BakebyApplicationTests` only gains a
  migrated database. Docker must be running; those tests are skipped without it, so do not accept a "green" run
  that skipped them.
- **Docs hook:** a `feat/*` commit that changes `src/main` must also change `plan.md`; each block updates its
  Status and Done-when boxes, which satisfies this.

## Alternatives not taken
- **One schema file and one seed file:** fewer files, but the `data-schema` rule says one concern per file and the
  seed would be unreviewable. Spec section 4 fixes the split.
- **Generate stock in SQL (`random()` or a formula over `row_number()`):** non-reproducible or order-dependent.
  Literals are reviewable and stable across databases.
- **Java-based or repeatable (`R__`) Flyway migrations for seed data:** more machinery, and repeatable migrations
  re-run on change, which the policy forbids ("seeds are never edited afterwards").
- **Load seed data from CSV or `COPY`:** needs files outside the migration folder and a path at runtime.
- **H2 for the tests:** forbidden by CLAUDE.md, and H2 does not support the regex `CHECK` or PostgreSQL types.
- **All tests in one block at the end:** loses the green-after-every-block rule. Tests live with their block.
- **Vertical slices through API layers:** nothing to slice; the intent excludes entities and endpoints.

## Proof
Tests per AC are in the Coverage check. Final run, with Docker running, pasted into the PR:
`./mvnw verify` (`BUILD SUCCESS`, `Failures: 0, Errors: 0`, and the container tests not skipped),
`./mvnw spotless:check`, `bash scripts/check-schema-rules.sh` and `bash scripts/check-api-rules.sh` ending with `OK`.
There is no endpoint, so the verifier has no call to make; it instead checks a fresh `docker compose down -v &&
docker compose up -d` plus `./mvnw spring-boot:run` starts, and counts the rows (3 stores, 6 categories, 10
allergens, 24 products, 56 variants, 168 stock rows).

## Coverage check
| Spec AC | Block |
|---------|-------|
| AC-1 | B1 |
| AC-2 | B1 (rerun in every block) |
| AC-3 | B1 |
| AC-4 | B2 |
| AC-5 | B3 |
| AC-6 | B2 |
| AC-7 | B4 |
| AC-8 | B2 |
| AC-9 | B3 |
| AC-10 | B1 |
| AC-11 | B5 |
| AC-12 | B1 |
| AC-13 | B4 |
| AC-14 | B4 |
| AC-15 | B3 |
| AC-16 | B4 |
| AC-17 | B5 |
| AC-18 | B5 |
| AC-19 | B1 |
| AC-20 | B1 |
| AC-21 | B5 |
| AC-22 | B4 |

## Assumptions
- The spec's `Status` line was set to `accepted` by Rahul (the spec template says `Approved`); the plan treats that as
  approval.
- Spec section 4 says "about 55" variants; this plan fixes it at 56, and the spec's AC-7 counts are satisfied.
- `image_key` values and the product and category descriptions are written by the implementer within the limits
  (descriptions 500 / 1000 characters, keys distinct 6-digit digit strings); the tests only check the rules.
- Docker is available for the tests and the final run.
- Tests are written by the `tester` agent and migrations by the `implementer`, per the role lanes in `CLAUDE.md`.
