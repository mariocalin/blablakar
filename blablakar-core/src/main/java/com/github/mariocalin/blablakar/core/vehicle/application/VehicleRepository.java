package com.github.mariocalin.blablakar.core.vehicle.application;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.util.Optional;

public interface VehicleRepository {

  /**
   * Persists a new vehicle. It is an error if the license plate belongs to another vehicle, also
   * when both are created at the same time.
   */
  Result<Vehicle, CreateVehicleError> create(Vehicle vehicle);

  Optional<Vehicle> find(VehicleId identifier);

  Optional<Vehicle> findByLicensePlate(LicensePlate licensePlate);
}
