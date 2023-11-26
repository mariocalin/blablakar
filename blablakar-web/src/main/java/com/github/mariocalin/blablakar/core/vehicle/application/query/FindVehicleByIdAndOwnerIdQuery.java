package com.github.mariocalin.blablakar.core.vehicle.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.Optional;

public record FindVehicleByIdAndOwnerIdQuery(@NonNull VehicleId vehicleId, @NonNull UserId ownerId) implements Query<Optional<Vehicle>> {

    public FindVehicleByIdAndOwnerIdQuery {
        Objects.requireNonNull(vehicleId);
        Objects.requireNonNull(ownerId);
    }

}
