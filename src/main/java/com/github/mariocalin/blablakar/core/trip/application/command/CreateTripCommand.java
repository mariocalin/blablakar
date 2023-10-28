package com.github.mariocalin.blablakar.core.trip.application.command;

import static java.util.Objects.requireNonNull;

import java.util.Optional;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.lang.NonNull;

public class CreateTripCommand extends Command {

  private final UserId ownerId;

  private final VehicleId vehicleId;

  private final TripDate tripDate;

  private final Location origin;

  private final Location destination;

  private final TripName tripName;

  public CreateTripCommand(@NonNull final UserId ownerId, @NonNull final VehicleId vehicleId, @NonNull final TripDate tripDate,
      @NonNull final Location origin, @NonNull final Location destination, @NonNull final TripName tripName) {
    this.ownerId = requireNonNull(ownerId, "ownerId no puede ser nulo");
    this.vehicleId = requireNonNull(vehicleId, "vehicleId no puede ser nulo");
    this.tripDate = requireNonNull(tripDate, "tripDate no puede ser nulo");
    this.origin = requireNonNull(origin, "origin no puede ser nulo");
    this.destination = requireNonNull(destination, "destination no puede ser nulo");
    this.tripName = requireNonNull(tripName, "tripName no puede ser nulo");
  }

  public UserId getOwnerId() {
    return ownerId;
  }

  public VehicleId getVehicleId() {
    return vehicleId;
  }

  public Optional<TripName> getName() {
    return Optional.ofNullable(tripName);
  }

  public TripDate getTripDate() {
    return tripDate;
  }

  public Location getOrigin() {
    return origin;
  }

  public Location getDestination() {
    return destination;
  }
}
