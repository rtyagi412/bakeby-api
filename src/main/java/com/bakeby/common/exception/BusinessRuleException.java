package com.bakeby.common.exception;

/**
 * The request is well formed but breaks a business rule (e.g. product unavailable at the store).
 * Maps to HTTP 422.
 */
public non-sealed class BusinessRuleException extends BakebyException {

  public BusinessRuleException(String message) {
    super(ErrorCode.BUSINESS_RULE_VIOLATION, message);
  }
}
