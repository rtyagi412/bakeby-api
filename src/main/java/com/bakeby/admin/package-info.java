/**
 * <b>Admin module</b>: the bakery catalog (stores, categories, products, variants, allergens,
 * per-store availability).
 *
 * <p>Catalog data is loaded only through Flyway seed migrations; there is no admin UI or write API.
 * This module exposes read services and read-only REST endpoints for the catalog.
 *
 * <p>Module rules:
 *
 * <ul>
 *   <li>Request flow: {@code controller -> service -> repository}. Controllers never touch
 *       repositories.
 *   <li>Admin must not depend on {@code com.bakeby.customer}.
 *   <li>Other modules may use this module only through its {@code service} and {@code dto}
 *       packages, never its {@code entity} or {@code repository} packages.
 *   <li>Shared infrastructure (errors, config, base entity, base repository) lives in {@code
 *       com.bakeby.common}.
 * </ul>
 */
package com.bakeby.admin;
