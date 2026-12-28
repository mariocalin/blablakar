package com.github.mariocalin.blablakar.core.trip.domain;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public record TripSeatRequest(
    UserId userId, OffsetDateTime requestDate, TripSeatRequestStatus status) {

  public TripSeatRequest {
    requireNonNull(userId, "userId must not be null");
    requireNonNull(requestDate, "requestDate must not be null");
    requireNonNull(status, "status must not be null");

    requestDate = requestDate.withOffsetSameInstant(ZoneOffset.UTC);
  }

  public enum TripSeatRequestStatus {
    REQUESTED,
    REJECTED,
    ACCEPTED
  }
}
