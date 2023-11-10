package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import org.springframework.lang.NonNull;

import java.util.Objects;

public record VehicleId(@NonNull Identifier value) {

    public VehicleId {
        Objects.requireNonNull(value, "value must not be null");
    }


    public static VehicleId from(@NonNull final String vehicleId) {
        return new VehicleId(IdentifierProvider.from(vehicleId));
    }
}
