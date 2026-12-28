package com.github.mariocalin.blablakar.core.vehicle.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class VehicleSeatsTest {

  @Test
  void a_vehicle_can_have_one_seat() {
    assertThat(VehicleSeats.from(1).value()).isEqualTo(1);
  }

  @Test
  void a_vehicle_must_have_at_least_one_seat() {
    assertThatThrownBy(() -> VehicleSeats.from(0)).isInstanceOf(IllegalArgumentException.class);
  }
}
