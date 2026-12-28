package com.github.mariocalin.blablakar.core.vehicle.domain;

import java.time.LocalDate;
import java.util.Objects;
import org.apache.commons.lang3.Range;

public record VehicleRegistrationDate(LocalDate value) {
  private static final Range<Integer> YEARS = Range.of(1900, 9999);

  public VehicleRegistrationDate {
    Objects.requireNonNull(value, "VehicleRegistrationDate value cannot be null");
    if (!YEARS.contains(value.getYear())) {
      throw new IllegalArgumentException("The year must be between 1900 and 9999");
    }
  }

  public static VehicleRegistrationDate from(final LocalDate value) {
    return new VehicleRegistrationDate(value);
  }

  public boolean isAfter(final LocalDate today) {
    return value.isAfter(today);
  }
}
