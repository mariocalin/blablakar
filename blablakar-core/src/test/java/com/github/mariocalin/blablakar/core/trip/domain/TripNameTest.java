package com.github.mariocalin.blablakar.core.trip.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TripNameTest {

  @Test
  void a_name_can_have_200_characters() {
    final String value = "a".repeat(200);

    assertThat(TripName.from(value).value()).isEqualTo(value);
  }

  @Test
  void a_name_cannot_have_more_than_200_characters() {
    final String value = "a".repeat(201);

    assertThatThrownBy(() -> TripName.from(value)).isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void a_name_cannot_be_blank(final String value) {
    assertThatThrownBy(() -> TripName.from(value)).isInstanceOf(IllegalArgumentException.class);
  }
}
