package com.github.mariocalin.blablakar.app.config;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

  /** The clock of the handlers. It is in UTC, so the current dates they get are in UTC too. */
  @Bean
  public Clock clock() {
    return Clock.systemUTC();
  }
}
