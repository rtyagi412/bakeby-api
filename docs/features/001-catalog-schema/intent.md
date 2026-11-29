# Intent: catalog schema and seed data
Author: Rahul (bakeby). Status: accepted.

## Problem
The Bakeby API has no database tables yet. The catalog read APIs and the customer features that come after
them (cart, checkout, orders) have nothing to read. An empty database also gives no data to build or test
against.

## Proposed outcome
Flyway migrations create the catalog tables for the admin side: stores, categories, products, variants,
allergens, the product-allergen link and per-store stock per variant. These are the only tables; nothing extra. Seed migrations then fill them with a small,
realistic set of bakery data:
- 3 stores, named sector-wise: "Faridabad Sector 88" (slug `faridabad-sector-88`), "Faridabad Sector 15" and
  "Faridabad Sector 10"
- 5 to 6 categories, in a flat structure (no parent or child categories)
- 20 to 30 products, each with variants
- about 10 allergens
- stock counts that differ from store to store and variant to variant

Rules the schema must support:
- Stores, categories and products have a slug, and the read APIs use slugs in URLs.
- Allergens are linked at product level only, not per variant.
- Each store has its own stock count per variant. The API treats a variant as available in a store when its
  count is greater than 0, so it is disabled automatically at zero. Nothing is stored or triggered for this.
- Variants are kept, in a flat structure. The price is per variant. Flavour is part of the variant (for example
  "Chocolate, 500 g"), not a separate table.
- Each variant is sold by unit: per piece or by weight.
  Weight is stored in grams.

The seed data is realistic, modelled on the range of a bakery website like Theobroma (for example cakes,
brownies, cookies, breads, savouries and desserts, with INR prices and typical allergens).

Every product and every category must have an image reference (required, never empty). For now it is a placeholder: a random number, not a
URL. No image files are downloaded or stored in this feature, and nothing is taken from the Theobroma site.
The owner will manage the images locally and later bind these references to a storage service, so the
column must be able to hold that reference later without a data change to the products.

The seed data lives in migrations (starting with `V010__seed_stores.sql`), so a fresh database comes up with a
usable catalog.

## Scope
In: schema migrations, seed migrations, both as one feature (`001-catalog-schema`).
Out: JPA entities, repositories, controllers or any API, admin users or roles, any write API, customer tables,
image upload, hosting or storage binding (later feature; images are placeholder numbers for now).

## Affected users and systems
Backend developers and the catalog read APIs built next. PostgreSQL 18 and Flyway. Customers see the data only
later, through those APIs.

## Constraints
- Follow CLAUDE.md and the `data-schema` skill: snake_case plural tables, FKs `<table>_id`, named constraints
  (`pk_ fk_ uq_ ck_ idx_`), `V<NNN>__<snake_case>.sql`.
- Money is `NUMERIC(10,2)` (INR). Time is `TIMESTAMPTZ`.
- `ddl-auto` stays `validate`.
- No new dependency.

## Assumptions
- All three stores are in Faridabad.
- Table columns are limited to the essentials (name, slug, description, image reference, price, unit, stock count,
  and on variants the optional flavour and piece count).
  No opening hours, no veg flag, no extra tables. The spec lists the exact columns.

## Open questions
- None left from the interview. The spec should confirm the exact columns.
