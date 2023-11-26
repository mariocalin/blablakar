package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import org.springframework.lang.NonNull;

public record VehicleModel(@NonNull String value) {

    public VehicleModel {
        Strings.requireNotBlank(value);
    }

    public static VehicleModel from(@NonNull final String value) {
        return new VehicleModel(value);
    }

}
