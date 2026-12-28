package com.github.mariocalin.blablakar.core.trip.domain;

import java.util.Objects;
import org.apache.commons.lang3.Range;

public record Location(Double latitude, Double longitude) {
  private static final Range<Double> LATITUDES = Range.of(-90.0, 90.0);
  private static final Range<Double> LONGITUDES = Range.of(-180.0, 180.0);

  public Location {
    Objects.requireNonNull(latitude, "latitude must not be null");
    Objects.requireNonNull(longitude, "longitude must not be null");
    if (!LATITUDES.contains(latitude)) {
      throw new IllegalArgumentException("Latitude must be between -90 and 90");
    }
    if (!LONGITUDES.contains(longitude)) {
      throw new IllegalArgumentException("Longitude must be between -180 and 180");
    }
  }
}
