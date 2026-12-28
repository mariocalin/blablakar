package com.github.mariocalin.blablakar.core.trip.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class LocationTest {

  @ParameterizedTest
  @CsvSource({"-90, -180", "0, 0", "90, 180"})
  void a_location_can_be_anywhere_on_the_earth(final double latitude, final double longitude) {
    assertThatCode(() -> new Location(latitude, longitude)).doesNotThrowAnyException();
  }

  @ParameterizedTest
  @CsvSource({"-90.1, 0", "90.1, 0", "0, -180.1", "0, 180.1", "NaN, 0", "0, NaN", "Infinity, 0"})
  void a_location_cannot_be_out_of_the_earth(final double latitude, final double longitude) {
    assertThatThrownBy(() -> new Location(latitude, longitude))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
