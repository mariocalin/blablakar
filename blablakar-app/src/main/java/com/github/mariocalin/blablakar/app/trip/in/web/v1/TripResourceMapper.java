package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import org.springframework.stereotype.Component;

@Component
public class TripResourceMapper {
  public TripResource mapToResource(final Trip trip) {
    return new TripResource(
        trip.tripId().value().toString(),
        trip.name().value(),
        trip.date().value(),
        new LocationResource(trip.origin().latitude(), trip.origin().longitude()),
        new LocationResource(trip.destination().latitude(), trip.destination().longitude()),
        trip.availableSeats(),
        trip.status().name(),
        trip.vehicleId().value().toString());
  }
}
