package com.github.mariocalin.blablakar.core.vehicle.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;

import java.util.Objects;
import java.util.Optional;

public record FindVehicleByIdQuery(VehicleId vehicleId) implements Query<Optional<Vehicle>> {

    public FindVehicleByIdQuery {
        Objects.requireNonNull(vehicleId);
    }

}
