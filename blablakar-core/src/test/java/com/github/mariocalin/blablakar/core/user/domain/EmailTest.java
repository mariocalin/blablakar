package com.github.mariocalin.blablakar.core.user.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailTest {

  @Test
  void an_email_has_a_name_and_a_domain() {
    final String value = "jane@mail.com";

    assertThat(Email.from(value).value()).isEqualTo(value);
  }

  @Test
  void an_email_is_case_insensitive() {
    final String value = "MyEmail@EmailPROVider.com";

    assertThat(Email.from(value).value()).isEqualTo("myemail@emailprovider.com");
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "jane", "jane@", "@mail.com", "jane@localhost"})
  void an_incomplete_email_is_rejected(final String value) {
    assertThatThrownBy(() -> Email.from(value)).isInstanceOf(IllegalArgumentException.class);
  }
}
