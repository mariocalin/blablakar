package com.github.mariocalin.blablakar.app.trip.out.persistence;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import org.springframework.data.relational.core.mapping.Table;

/** A row of the table of seat requests. Its date is in UTC, as the one of {@link TripRow}. */
@Table("trip_seat_requests")
record TripSeatRequestRow(UUID userId, LocalDateTime requestDate, String status) {

  static TripSeatRequestRow from(final TripSeatRequest request) {
    return new TripSeatRequestRow(
        request.userId().value(), request.requestDate().toLocalDateTime(), request.status().name());
  }

  TripSeatRequest toTripSeatRequest() {
    return new TripSeatRequest(
        new UserId(userId),
        requestDate.atOffset(ZoneOffset.UTC),
        TripSeatRequestStatus.valueOf(status));
  }
}
