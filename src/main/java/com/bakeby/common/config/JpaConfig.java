package com.bakeby.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Global JPA setup: enables auditing so {@code BaseEntity} timestamps are filled automatically. */
@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing
public class JpaConfig {}
