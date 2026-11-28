package com.bakeby.common.exception;

/** A requested resource does not exist. Maps to HTTP 404. */
public non-sealed class ResourceNotFoundException extends BakebyException {

  public ResourceNotFoundException(String resource, Object id) {
    this("%s with id %s was not found".formatted(resource, id));
  }

  public ResourceNotFoundException(String message) {
    super(ErrorCode.RESOURCE_NOT_FOUND, message);
  }
}
