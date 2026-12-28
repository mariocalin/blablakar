package com.github.mariocalin.blablakar.core.trip.domain;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

public record TripDate(OffsetDateTime value) {
  private static final int MAX_YEAR = 9999;

  public TripDate {
    Objects.requireNonNull(value);

    value = value.withOffsetSameInstant(ZoneOffset.UTC);
    if (value.getYear() > MAX_YEAR) {
      throw new IllegalArgumentException("The year must not be after " + MAX_YEAR);
    }
  }

  public static TripDate from(final OffsetDateTime dateTime) {
    return new TripDate(dateTime);
  }

  public boolean isAfter(final OffsetDateTime moment) {
    return value.isAfter(moment);
  }
}
