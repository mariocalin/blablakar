package com.github.mariocalin.blablakar.core.trip.domain;

import java.util.Objects;
import java.util.UUID;

public record TripId(UUID value) {

  public TripId {
    Objects.requireNonNull(value, "value must not be null");
  }

  public static TripId generate() {
    return new TripId(UUID.randomUUID());
  }

  public static TripId from(final String value) {
    return new TripId(UUID.fromString(value));
  }
}
