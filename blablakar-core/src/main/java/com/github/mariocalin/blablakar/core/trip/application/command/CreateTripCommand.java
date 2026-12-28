package com.github.mariocalin.blablakar.core.trip.application.command;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.jspecify.annotations.Nullable;

public record CreateTripCommand(
    @Traced UserId ownerId,
    @Traced VehicleId vehicleId,
    @Traced TripDate tripDate,
    Location origin,
    Location destination,
    TripName tripName,
    @Traced @Nullable Integer seats)
    implements Command<Trip, CreateTripCommandHandlerError> {

  public CreateTripCommand {
    requireNonNull(ownerId, "ownerId must not be null");
    requireNonNull(vehicleId, "vehicleId must not be null");
    requireNonNull(tripDate, "tripDate must not be null");
    requireNonNull(origin, "origin must not be null");
    requireNonNull(destination, "destination must not be null");
    requireNonNull(tripName, "tripName must not be null");
  }
}
