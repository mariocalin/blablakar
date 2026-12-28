package com.github.mariocalin.blablakar.core.arch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class ResultTest {

  @Test
  void ok_has_the_value() {
    assertThat(describe(Result.ok("Hello"))).isEqualTo("value Hello");
  }

  @Test
  void error_has_the_error() {
    assertThat(describe(Result.error(42))).isEqualTo("error 42");
  }

  @Test
  void value_and_error_cannot_be_null() {
    assertThatNullPointerException().isThrownBy(() -> Result.ok(null));
    assertThatNullPointerException().isThrownBy(() -> Result.error(null));
  }

  private static String describe(final Result<String, Integer> result) {
    return switch (result) {
      case Result.Ok(final var value) -> "value " + value;
      case Result.Err(final var error) -> "error " + error;
    };
  }
}
