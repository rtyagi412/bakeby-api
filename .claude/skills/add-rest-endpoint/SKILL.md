---
name: add-rest-endpoint
description: Add a REST endpoint to the Bakeby API (controller, service, DTO records, validation, OpenAPI docs, tests). Use when exposing catalog read APIs or customer features over HTTP.
---

# Add a REST endpoint

## Shape
`Controller (HTTP + validation) -> Service (@Transactional, mapping) -> Repository`. Controllers never
touch repositories or return entities.

## Steps
1. Design the contract first: method, path, query params, request/response records, status codes, errors.
   - Paths: `/api/v1/<plural-resource>`, kebab-case; nested only for real ownership
     (`/api/v1/stores/{storeId}/products`).
   - Lists return a page: `{ "content": [...], "page": 0, "size": 20, "totalElements": 57 }` using a small
     `PageResponse<T>` record in `common` (don't serialize Spring's `Page` directly).
   - Lookups by public key use slugs where it reads better (`/products/{slug}`).
2. DTOs as records in `<feature>/dto`, e.g. `ProductSummaryResponse`, `ProductDetailResponse`.
   Request records get Bean Validation annotations (`@NotBlank`, `@Positive`, `@Size`).
3. Service method with `@Transactional(readOnly = true)` for reads. Map entity -> DTO here.
   Throw a domain exception (e.g. `NotFoundException`) for missing resources.
4. Controller:
   ```java
   @RestController
   @RequestMapping("/api/v1/products")
   @Tag(name = "Catalog")
   class ProductController {
       private final ProductService service;
       ProductController(ProductService service) { this.service = service; }

       @GetMapping("/{slug}")
       @Operation(summary = "Get a product with its variants and allergens")
       ProductDetailResponse get(@PathVariable String slug) { return service.getBySlug(slug); }
   }
   ```
5. Errors: the global `@RestControllerAdvice` in `common` maps exceptions to `ProblemDetail`
   (404 not found, 400 validation with field errors, 409 conflicts). Add a mapping there if you introduce a
   new exception type; don't build error bodies in controllers.
6. OpenAPI: `@Tag` per controller, `@Operation(summary=...)` per method, `@ApiResponse` for non-200 codes.
   Check it renders at `/swagger-ui.html`.
7. Tests (or delegate to the `test-writer` subagent):
   - `@WebMvcTest(ProductController.class)` with a mocked service: 200 body shape, 404 Problem Details, 400 validation.
   - Service/repository behaviour against Testcontainers if it has real query logic.
8. Run `/verify`.

## Customer endpoints (phase 4)
Authenticated routes live under `/api/v1/me/...` (cart, orders) and read the customer from the JWT
principal, never from a request parameter. Check ownership in the service.
