package com.github.mariocalin.blablakar.app.config.jwt;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Base64;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtEncoder;

class JwtConfigTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withUserConfiguration(ClockTestConfig.class, JwtConfig.class)
          .withPropertyValues("jwt.expiration=3600000");

  @Test
  void the_application_does_not_start_without_a_key() {
    contextRunner.run(context ->
        assertThat(context)
            .hasFailed()
            .getFailure()
            .rootCause()
            .hasMessageContaining("jwt.secret"));
  }

  @Test
  void the_application_does_not_start_with_a_key_shorter_than_256_bits() {
    contextRunner
        .withPropertyValues("jwt.secret=" + secretOfBytes(31))
        .run(context ->
            assertThat(context)
                .hasFailed()
                .getFailure()
                .rootCause()
                .hasMessageContaining("at least 256 bits"));
  }

  @Test
  void the_application_starts_with_a_key_of_256_bits() {
    contextRunner
        .withPropertyValues("jwt.secret=" + secretOfBytes(32))
        .run(context -> assertThat(context).hasNotFailed().hasSingleBean(JwtEncoder.class));
  }

  private static String secretOfBytes(final int length) {
    return Base64.getEncoder().encodeToString("k".repeat(length).getBytes(StandardCharsets.UTF_8));
  }

  @Configuration
  static class ClockTestConfig {
    @Bean
    Clock clock() {
      return Clock.systemUTC();
    }
  }
}
