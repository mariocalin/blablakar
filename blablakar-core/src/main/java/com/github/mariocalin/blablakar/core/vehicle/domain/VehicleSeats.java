package com.github.mariocalin.blablakar.core.vehicle.domain;

import java.util.Objects;

public record VehicleSeats(Integer value) {

  public VehicleSeats {
    Objects.requireNonNull(value, "VehicleSeats value cannot be null");

    if (value < 1) {
      throw new IllegalArgumentException("A vehicle must have at least one seat");
    }
  }

  public static VehicleSeats from(final Integer value) {
    return new VehicleSeats(value);
  }
}
