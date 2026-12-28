package com.github.mariocalin.blablakar.core.vehicle.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class VehicleModelTest {

  @Test
  void a_model_can_have_100_characters() {
    final String model = "a".repeat(100);

    assertThat(VehicleModel.from(model).value()).isEqualTo(model);
  }

  @Test
  void a_model_cannot_have_more_than_100_characters() {
    final String model = "a".repeat(101);

    assertThatThrownBy(() -> VehicleModel.from(model)).isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "   "})
  void a_model_cannot_be_blank(final String value) {
    assertThatThrownBy(() -> VehicleModel.from(value)).isInstanceOf(IllegalArgumentException.class);
  }
}
