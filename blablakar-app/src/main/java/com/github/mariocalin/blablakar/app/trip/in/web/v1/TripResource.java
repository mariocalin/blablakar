package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import com.github.mariocalin.blablakar.core.trip.domain.TripStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.Objects;

public record TripResource(
    String id,
    String name,
    OffsetDateTime date,
    LocationResource origin,
    LocationResource destination,
    Integer seats,
    @Schema(implementation = TripStatus.class) String status,
    String vehicleId) {

  public TripResource {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(name, "name must not be null");
    Objects.requireNonNull(date, "date must not be null");
    Objects.requireNonNull(origin, "origin must not be null");
    Objects.requireNonNull(destination, "destination must not be null");
    Objects.requireNonNull(seats, "seats must not be null");
    Objects.requireNonNull(status, "status must not be null");
    Objects.requireNonNull(vehicleId, "vehicleId must not be null");
  }
}
