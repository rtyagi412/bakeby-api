package com.bakeby.common.exception;

/**
 * The request conflicts with the current state (e.g. email already registered). Maps to HTTP 409.
 */
public non-sealed class ConflictException extends BakebyException {

  public ConflictException(String message) {
    super(ErrorCode.CONFLICT, message);
  }
}
