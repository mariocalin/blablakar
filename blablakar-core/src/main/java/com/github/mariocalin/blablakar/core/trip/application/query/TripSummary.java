package com.github.mariocalin.blablakar.core.trip.application.query;

import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import java.time.OffsetDateTime;

/** What other features can know about a trip. It has plain values, not the types of the trip domain. */
public record TripSummary(String name, OffsetDateTime date, Place origin, Place destination) {

  public record Place(double latitude, double longitude) {

    private static Place from(final Location location) {
      return new Place(location.latitude(), location.longitude());
    }
  }

  static TripSummary from(final Trip trip) {
    return new TripSummary(
        trip.name().value(),
        trip.date().value(),
        Place.from(trip.origin()),
        Place.from(trip.destination()));
  }
}
