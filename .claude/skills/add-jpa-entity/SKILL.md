---
name: add-jpa-entity
description: Add or update a Spring Data JPA entity and repository that maps an existing Bakeby table. Use after writing a migration, or when a feature needs to read/write a table.
---

# Add a JPA entity + repository

The schema is owned by Flyway; the entity must match it exactly (`spring.jpa.hibernate.ddl-auto=validate`).

## Steps
1. Read the migration(s) that define the table.
2. Create the entity in its feature package, e.g. `com.bakeby.catalog.product.Product`:
   ```java
   @Entity
   @Table(name = "products")
   public class Product {
       @Id
       @GeneratedValue(strategy = GenerationType.IDENTITY)
       private Long id;

       @ManyToOne(fetch = FetchType.LAZY, optional = false)
       @JoinColumn(name = "category_id")
       private Category category;

       @Column(nullable = false)
       private String name;

       @OneToMany(mappedBy = "product")
       private List<ProductVariant> variants = new ArrayList<>();

       protected Product() {} // for JPA
       // getters; setters only where the domain needs mutation
   }
   ```
   - `FetchType.LAZY` on every `@ManyToOne`/`@OneToOne`.
   - No Lombok `@Data`; `equals/hashCode` only on id (or not at all).
   - `BigDecimal` for money, `Instant` for `TIMESTAMPTZ`, `String` + `@Enumerated(EnumType.STRING)` for
     TEXT+CHECK columns.
   - Bidirectional relations only when a query needs them.
3. Repository: `interface ProductRepository extends JpaRepository<Product, Long>`.
   - Derived queries for simple lookups (`findBySlug`).
   - For list endpoints, avoid N+1: `@EntityGraph(attributePaths = {"variants"})` or a JPQL fetch join,
     or a DTO projection query.
4. Test: `@DataJpaTest` + `@AutoConfigureTestDatabase(replace = NONE)` + Testcontainers Postgres, so Flyway
   runs the real migrations. Assert the mapping loads seeded rows and a custom query returns what's expected.
