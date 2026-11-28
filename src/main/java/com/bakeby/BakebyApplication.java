package com.bakeby;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Bakeby API: a modular monolith with two business modules.
 *
 * <ul>
 *   <li>{@code com.bakeby.admin}: catalog (stores, categories, products, variants, allergens),
 *       seeded via Flyway
 *   <li>{@code com.bakeby.customer}: login, cart, orders, order tracking
 *   <li>{@code com.bakeby.common}: global exception handling, configuration and shared
 *       persistence/web types
 * </ul>
 *
 * Keep this class free of {@code @Enable*} annotations so test slices stay light; put them in
 * {@code common.config}.
 */
@SpringBootApplication
public class BakebyApplication {

  static void main(String[] args) {
    SpringApplication.run(BakebyApplication.class, args);
  }
}
