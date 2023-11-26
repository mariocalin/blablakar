package com.github.mariocalin.blablakar.core.vehicle.infrastructure;

import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class InMemoryVehicleRepository implements VehicleRepository {

    private final Set<Vehicle> vehicles;

    public InMemoryVehicleRepository() {
        vehicles = Collections.synchronizedSet(new HashSet<>());
    }

    @Override
    public void save(final Vehicle vehicle) {
        vehicles.add(vehicle);
    }

    @Override
    public Optional<Vehicle> find(final VehicleId identifier) {
        return vehicles.stream().filter(v -> v.id().equals(identifier)).findAny();
    }

    @Override
    public Optional<Vehicle> findByLicensePlate(final LicensePlate licensePlate) {
        return vehicles.stream().filter(v -> v.licensePlate().equals(licensePlate)).findAny();
    }
}