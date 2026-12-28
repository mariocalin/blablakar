package com.github.mariocalin.blablakar.core.vehicle.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class VehicleRegistrationDateTest {

  @ParameterizedTest
  @ValueSource(strings = {"1900-01-01", "9999-12-31"})
  void the_year_can_be_from_1900_to_9999(final LocalDate date) {
    assertThatCode(() -> VehicleRegistrationDate.from(date)).doesNotThrowAnyException();
  }

  @ParameterizedTest
  @ValueSource(strings = {"1899-12-31", "+10000-01-01"})
  void the_year_cannot_be_out_of_1900_to_9999(final LocalDate date) {
    assertThatThrownBy(() -> VehicleRegistrationDate.from(date))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
