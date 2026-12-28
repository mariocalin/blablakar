package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;

public record VehicleModel(String value) {
  private static final int MAX_LENGTH = 100;

  public VehicleModel {
    Strings.requireNotBlank(value);
    if (value.length() > MAX_LENGTH) {
      throw new IllegalArgumentException(
          "Value must not be greater than " + MAX_LENGTH + " characters");
    }
  }

  public static VehicleModel from(final String value) {
    return new VehicleModel(value);
  }
}
