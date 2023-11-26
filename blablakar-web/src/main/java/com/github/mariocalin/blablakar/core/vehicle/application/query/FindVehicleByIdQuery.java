package com.github.mariocalin.blablakar.core.vehicle.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.Optional;

public record FindVehicleByIdQuery(@NonNull VehicleId vehicleId) implements Query<Optional<Vehicle>> {

    public FindVehicleByIdQuery {
        Objects.requireNonNull(vehicleId);
    }

}
