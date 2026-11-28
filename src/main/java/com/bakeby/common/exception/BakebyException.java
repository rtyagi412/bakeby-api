package com.bakeby.common.exception;

import lombok.Getter;

/**
 * Root of every application exception. The hierarchy is {@code sealed}, so the global handler's
 * {@code switch} over it is checked by the compiler. Modules add their own exceptions by extending
 * one of the permitted (non-sealed) subclasses, e.g. {@code class OutOfStockException extends
 * BusinessRuleException}.
 */
@Getter
public abstract sealed class BakebyException extends RuntimeException
    permits ResourceNotFoundException, BusinessRuleException, ConflictException {

  private final ErrorCode errorCode;

  protected BakebyException(ErrorCode errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }
}
