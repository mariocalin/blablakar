package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;

public record TripName(String value) {

  public TripName {
    Strings.requireNotBlank(value);
    if (value.length() > 200) {
      throw new IllegalArgumentException("Value must not be greater than 200 characters");
    }
  }

  public static TripName from(final String value) {
    return new TripName(value);
  }
}
