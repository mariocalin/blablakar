package com.github.mariocalin.blablakar.app.shared.persistence;

import java.util.Map;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mariadb.MariaDBContainer;

@TestConfiguration(proxyBeanMethods = false)
class MariaDbTestConfiguration {

  /** Static, so that all the test classes share one container. */
  private static final MariaDBContainer MARIADB = new MariaDBContainer("mariadb:11.8");

  static {
    MARIADB.withTmpFs(Map.of("/var/lib/mysql", "rw"));
  }

  @Bean
  @ServiceConnection
  MariaDBContainer mariaDb() {
    return MARIADB;
  }
}
