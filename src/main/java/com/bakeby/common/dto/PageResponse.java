package com.bakeby.common.dto;

import java.util.List;
import java.util.function.Function;
import org.springframework.data.domain.Page;

/**
 * Stable JSON shape for paged list endpoints, so controllers never serialise Spring's {@link Page}
 * directly.
 *
 * @param <T> item type (a response DTO record)
 */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

  public PageResponse {
    items = List.copyOf(items);
  }

  public static <T> PageResponse<T> from(Page<T> page) {
    return new PageResponse<>(
        page.getContent(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages());
  }

  public static <E, T> PageResponse<T> from(Page<E> page, Function<? super E, ? extends T> mapper) {
    return from(page.map(mapper));
  }
}
