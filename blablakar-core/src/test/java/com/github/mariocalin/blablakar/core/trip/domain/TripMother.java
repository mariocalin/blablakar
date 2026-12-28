package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class TripMother {

  public static Trip tripOfSeats(final int seats) {
    return tripOfSeats(TripSeats.fromAvailableSeats(seats));
  }

  static Trip tripOfSeats(final TripSeats seats) {
    return tripOf(seats, TripStatus.PENDING);
  }

  static Trip completedTrip() {
    return tripOf(TripSeats.fromAvailableSeats(2), TripStatus.COMPLETED);
  }

  private static Trip tripOf(final TripSeats seats, final TripStatus status) {
    return new Trip(
        TripId.generate(),
        UserId.generate(),
        VehicleId.generate(),
        new TripName("Test trip"),
        new TripDate(OffsetDateTime.now(ZoneOffset.UTC).plusDays(7)),
        LocationMother.create(),
        LocationMother.create(),
        seats,
        status);
  }
}
