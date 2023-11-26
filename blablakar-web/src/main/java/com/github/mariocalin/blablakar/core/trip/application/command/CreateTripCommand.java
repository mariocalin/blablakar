package com.github.mariocalin.blablakar.core.trip.application.command;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.lang.NonNull;

import static java.util.Objects.requireNonNull;

public record CreateTripCommand(@NonNull UserId ownerId, @NonNull VehicleId vehicleId, @NonNull TripDate tripDate, @NonNull Location origin,
                                @NonNull Location destination, @NonNull TripName tripName) implements Command {

    public CreateTripCommand {
        requireNonNull(ownerId, "ownerId no puede ser nulo");
        requireNonNull(vehicleId, "vehicleId no puede ser nulo");
        requireNonNull(tripDate, "tripDate no puede ser nulo");
        requireNonNull(origin, "origin no puede ser nulo");
        requireNonNull(destination, "destination no puede ser nulo");
        requireNonNull(tripName, "tripName no puede ser nulo");
    }
    
}
