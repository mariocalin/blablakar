package com.github.mariocalin.blablakar.core.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PlainPasswordTest {

  @Test
  void the_text_of_a_plain_password_does_not_show_its_value() {
    final var password = PlainPassword.from("12345ABCDE");

    assertThat(password.toString()).doesNotContain("12345ABCDE");
  }

  @Test
  void a_password_can_have_6_characters() {
    final String value = "a".repeat(6);

    assertThat(PlainPassword.from(value).value()).isEqualTo(value);
  }

  @Test
  void a_password_can_have_72_bytes() {
    final String value = "ñ".repeat(36);

    assertThat(PlainPassword.from(value).value()).isEqualTo(value);
  }

  @Test
  void a_password_cannot_have_more_than_72_bytes() {
    final String value = "ñ".repeat(37);

    assertThatThrownBy(() -> PlainPassword.from(value))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "12345", "      "})
  void a_password_cannot_be_short_or_blank(final String value) {
    assertThatThrownBy(() -> PlainPassword.from(value))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
