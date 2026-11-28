package com.bakeby.common.web;

/**
 * Base paths shared by all controllers, e.g. {@code @RequestMapping(ApiPaths.V1 + "/products")}.
 */
public final class ApiPaths {

  public static final String V1 = "/api/v1";

  private ApiPaths() {}
}
