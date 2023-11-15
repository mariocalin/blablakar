package com.github.mariocalin.blablakar.core.trip.application.command;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.trip.application.domain.LocationMother;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;

import java.time.LocalDateTime;

class CreateTripCommandMother {

    static CreateTripCommand create() {
        return new CreateTripCommand(new UserId(Identifier.provide()), new VehicleId(Identifier.provide()),
                new TripDate(LocalDateTime.now()), LocationMother.create(), LocationMother.create(), new TripName("This is a trip sample"));
    }

}
