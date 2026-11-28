package com.bakeby.common.persistence;

import com.bakeby.common.exception.ResourceNotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

/**
 * Base interface for every repository in every module.
 *
 * @param <T> entity type
 * @param <ID> id type
 */
@NoRepositoryBean
public interface BaseRepository<T, ID> extends JpaRepository<T, ID> {

  /**
   * Loads an entity or throws {@link ResourceNotFoundException}, which the global handler turns
   * into a 404.
   *
   * @param resource name used in the error message, e.g. {@code "Product"}
   */
  default T getRequired(ID id, String resource) {
    return findById(id).orElseThrow(() -> new ResourceNotFoundException(resource, id));
  }
}
