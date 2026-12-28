package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import java.util.Objects;

public record LocationResource(Double latitude, Double longitude) {

  public LocationResource {
    Objects.requireNonNull(latitude);
    Objects.requireNonNull(longitude);
  }
}
