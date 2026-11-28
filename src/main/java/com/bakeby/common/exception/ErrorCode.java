package com.bakeby.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Machine-readable error codes returned in the {@code code} property of every Problem Details
 * response. Add a constant here when a module needs a new error type; the HTTP status lives next to
 * the code.
 */
public enum ErrorCode {
  RESOURCE_NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),
  VALIDATION_FAILED(HttpStatus.BAD_REQUEST, "Validation failed"),
  MALFORMED_REQUEST(HttpStatus.BAD_REQUEST, "Malformed request"),
  BUSINESS_RULE_VIOLATION(HttpStatus.UNPROCESSABLE_CONTENT, "Business rule violation"),
  CONFLICT(HttpStatus.CONFLICT, "Conflict"),
  INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");

  private final HttpStatus status;
  private final String title;

  ErrorCode(HttpStatus status, String title) {
    this.status = status;
    this.title = title;
  }

  public HttpStatus status() {
    return status;
  }

  public String title() {
    return title;
  }
}
