package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import org.springframework.stereotype.Component;

@Component
public class TripResourceMapper {
    public TripResource mapToResource(final Trip trip) {
        return new TripResource(
                trip.getTripId().value().getPlainValue(),
                trip.getName().value(),
                trip.getDate().value(),
                new LocationResource(trip.getOrigin().latitude(), trip.getOrigin().longitude()),
                new LocationResource(trip.getOrigin().latitude(), trip.getOrigin().longitude()),
                trip.getCountAvailableSeats(),
                trip.getVehicleId().value().getPlainValue()
        );
    }
}
