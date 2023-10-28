package com.github.mariocalin.blablakar.core.vehicle.application.query;

import java.util.Optional;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;

public class FindVehicleByIdQuery extends Query<Optional<Vehicle>> {

  private final VehicleId vehicleId;

  public FindVehicleByIdQuery(final VehicleId vehicleId) {
    this.vehicleId = vehicleId;
  }

  public VehicleId getVehicleId() {
    return vehicleId;
  }
}
