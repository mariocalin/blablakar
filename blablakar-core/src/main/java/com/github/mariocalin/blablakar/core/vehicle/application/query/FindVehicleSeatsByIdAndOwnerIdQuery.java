package com.github.mariocalin.blablakar.core.vehicle.application.query;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.util.Optional;

/**
 * Finds the number of seats of a vehicle, for the features that refer to a vehicle. It is empty when
 * the vehicle does not exist or belongs to another user.
 */
public record FindVehicleSeatsByIdAndOwnerIdQuery(VehicleId vehicleId, UserId ownerId)
    implements Query<Optional<Integer>> {

  public FindVehicleSeatsByIdAndOwnerIdQuery {
    requireNonNull(vehicleId, "vehicleId must not be null");
    requireNonNull(ownerId, "ownerId must not be null");
  }
}
