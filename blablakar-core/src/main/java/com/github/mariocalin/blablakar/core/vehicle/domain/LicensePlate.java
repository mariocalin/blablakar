package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;

public record LicensePlate(String value) {
  private static final String regex = "^[A-Z]{2}[0-9]{4}[B-DF-HJ-NP-TV-Z]{3}$";

  public LicensePlate {
    Strings.requireNotBlank(value);
    if (!value.matches(regex)) {
      throw new IllegalArgumentException("License plate " + value + " value must match " + regex);
    }
  }

  public static LicensePlate from(final String value) {
    return new LicensePlate(value);
  }
}
