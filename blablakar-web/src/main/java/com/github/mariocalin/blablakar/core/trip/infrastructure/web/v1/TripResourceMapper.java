package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import org.springframework.stereotype.Component;

@Component
public class TripResourceMapper {
    public TripResource mapToResource(final Trip trip) {
        return new TripResource(trip.getTripId().value().getPlainValue(), trip.getName().value(), trip.getDate().value(),
                new LocationResource(trip.getOrigin().latitude(), trip.getOrigin().longitude()),
                new LocationResource(trip.getDestination().latitude(), trip.getDestination().longitude()), trip.getCountAvailableSeats(),
                trip.getVehicleId().value().getPlainValue());
    }
}
