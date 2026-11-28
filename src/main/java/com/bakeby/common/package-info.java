/**
 * Shared kernel used by every module: global exception handling ({@code exception}), application
 * configuration ({@code config}), JPA base types ({@code persistence}), shared DTOs ({@code dto})
 * and web constants ({@code web}). Must not depend on {@code admin} or {@code customer}.
 */
package com.bakeby.common;
