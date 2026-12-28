package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.Objects;

public record SeatRequestResource(
    String tripId,
    OffsetDateTime requestDate,
    @Schema(implementation = TripSeatRequestStatus.class) String status) {

  public SeatRequestResource {
    Objects.requireNonNull(tripId, "tripId must not be null");
    Objects.requireNonNull(requestDate, "requestDate must not be null");
    Objects.requireNonNull(status, "status must not be null");
  }
}
