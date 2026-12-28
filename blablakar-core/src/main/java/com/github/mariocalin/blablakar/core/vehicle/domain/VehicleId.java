package com.github.mariocalin.blablakar.core.vehicle.domain;

import java.util.Objects;
import java.util.UUID;

public record VehicleId(UUID value) {

  public VehicleId {
    Objects.requireNonNull(value, "value must not be null");
  }

  public static VehicleId generate() {
    return new VehicleId(UUID.randomUUID());
  }

  public static VehicleId from(final String value) {
    return new VehicleId(UUID.fromString(value));
  }
}
