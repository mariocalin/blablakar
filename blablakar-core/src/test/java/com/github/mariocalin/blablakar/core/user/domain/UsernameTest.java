package com.github.mariocalin.blablakar.core.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UsernameTest {

  @ParameterizedTest
  @ValueSource(ints = {5, 24})
  void a_username_can_have_from_5_to_24_characters(final int length) {
    final String value = "a".repeat(length);

    assertThat(Username.from(value).value()).isEqualTo(value);
  }

  @ParameterizedTest
  @ValueSource(ints = {4, 25})
  void a_username_cannot_have_other_lengths(final int length) {
    final String value = "a".repeat(length);

    assertThatThrownBy(() -> Username.from(value)).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_username_cannot_be_blank() {
    final String value = " ".repeat(5);

    assertThatThrownBy(() -> Username.from(value)).isInstanceOf(IllegalArgumentException.class);
  }
}
