package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;

import java.time.LocalDateTime;

class TripMother {

    static Trip tripOfSeats(final int seats) {
        return new Trip(
                new TripId(Identifier.provide()),
                new UserId(Identifier.provide()),
                new VehicleId(Identifier.provide()),
                new TripName("Test trip"),
                new TripDate(LocalDateTime.now()),
                LocationMother.create(),
                LocationMother.create(),
                TripSeats.fromAvailableSeats(seats)
        );
    }

}
