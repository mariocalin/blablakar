package com.github.mariocalin.blablakar.core.vehicle.application;

import java.util.Optional;

import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;

public interface VehicleRepository {

  void save(Vehicle vehicle);

  Optional<Vehicle> find(VehicleId identifier);

  Optional<Vehicle> findByLicensePlate(LicensePlate licensePlate);
}
