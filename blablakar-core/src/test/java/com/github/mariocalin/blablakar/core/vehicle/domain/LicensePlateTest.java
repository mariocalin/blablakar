package com.github.mariocalin.blablakar.core.vehicle.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class LicensePlateTest {

  @ParameterizedTest
  @ValueSource(strings = {"ES1234BCD", "ES3403KSY"})
  void a_license_plate_has_two_letters_four_numbers_and_three_consonants(final String value) {
    assertThat(LicensePlate.from(value).value()).isEqualTo(value);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {"E1234BCD", "ESP1234BCD", "ES123BCD", "ES1234ACS", "ES1234BCU", "es1234bcd"})
  void a_license_plate_with_another_format_is_rejected(final String value) {
    assertThatThrownBy(() -> LicensePlate.from(value)).isInstanceOf(IllegalArgumentException.class);
  }
}
