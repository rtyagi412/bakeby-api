package com.bakeby.common.exception;

/**
 * One invalid field in a request, listed under {@code errors} in a validation Problem Details
 * response.
 */
public record FieldViolation(String field, String message) {}
