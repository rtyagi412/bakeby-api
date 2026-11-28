---
name: write-seed-data
description: Write Flyway seed-data migrations for Bakeby catalog data (stores, categories, products, variants, allergens, per-store availability). Use when adding or extending sample catalog data.
---

# Write catalog seed data

All catalog data comes from seed migrations; there is no admin API. Seed data should feel like a real
Indian premium bakery chain (cakes, pastries, brownies, cookies, breads, gift hampers), but use
**original** names and descriptions. Do not copy any real brand's product names, copy, or images.

## Rules
- A seed migration is a normal versioned migration with a `seed_` prefix: `V<NNN>__seed_<what>.sql`.
  It follows the same immutability rule. To change seeded rows later, add a new `V<NNN>__seed_update_...` migration.
- One concern per file, in dependency order: allergens -> categories -> stores -> products -> variants
  -> product_allergens -> store availability.
- Never hard-code identity ids. Reference rows by a natural key (`slug`, `code`) using sub-selects:
  ```sql
  INSERT INTO products (category_id, slug, name, description, is_veg)
  SELECT c.id, 'dark-truffle-cake', 'Dark Truffle Cake', 'Layers of chocolate sponge and ganache.', true
  FROM categories c WHERE c.slug = 'cakes';
  ```
  Multi-row: `INSERT ... SELECT ... FROM (VALUES (...), (...)) AS v(...) JOIN categories c ON c.slug = v.category_slug;`
- Prices in INR as `NUMERIC(10,2)`; variants carry their own price (e.g. 0.5 kg / 1 kg, box of 6 / 12).
- Keep volume small but realistic: about 3-5 stores across 2-3 cities, 6-8 categories, 30-40 products,
  1-3 variants each, the 14 standard allergens (or the subset used), and availability that differs by store
  so per-store filtering can be tested.
- Mark eggless / veg properly; it matters to Indian customers.
- Image fields: use placeholder paths like `/images/products/<slug>.jpg`, not external URLs.

## Steps
1. Read the current schema migrations so column names and constraints match.
2. Write the file(s), then run the app or a `@DataJpaTest` against Testcontainers to make sure they apply.
3. Sanity-check with a count query per table, and that every product has at least one variant and is
   available in at least one store.
