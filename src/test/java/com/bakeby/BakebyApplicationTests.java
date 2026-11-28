package com.bakeby;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Boots the whole app against a real PostgreSQL (Flyway + JPA validate). Skipped when Docker is not
 * available.
 */
@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class BakebyApplicationTests {

  @TestConfiguration(proxyBeanMethods = false)
  static class Postgres {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
      return new PostgreSQLContainer("postgres:18-alpine");
    }
  }

  @Test
  void contextLoads() {}
}
