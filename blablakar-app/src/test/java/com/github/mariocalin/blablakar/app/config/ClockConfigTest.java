package com.github.mariocalin.blablakar.app.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class ClockConfigTest {

  @Test
  void the_clock_is_in_utc() {
    assertThat(new ClockConfig().clock().getZone()).isEqualTo(ZoneOffset.UTC);
  }
}
