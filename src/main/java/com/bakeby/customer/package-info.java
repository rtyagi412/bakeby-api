/**
 * <b>Customer module</b>: everything a shopper does: sign-up/login, cart, checkout, orders and
 * order tracking.
 *
 * <p>Module rules:
 *
 * <ul>
 *   <li>Request flow: {@code controller -> service -> repository}. Controllers never touch
 *       repositories.
 *   <li>Catalog data (products, prices, stores) is read through {@code com.bakeby.admin.service}
 *       and {@code com.bakeby.admin.dto} only, never the admin entities or repositories.
 *   <li>Shared infrastructure (errors, config, base entity, base repository) lives in {@code
 *       com.bakeby.common}.
 * </ul>
 */
package com.bakeby.customer;
