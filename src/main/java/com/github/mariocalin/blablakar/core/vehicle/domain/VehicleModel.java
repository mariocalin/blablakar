package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

public class VehicleModel extends ValueObject<String> {

    private VehicleModel(final String value) {
        super(value);
    }

    public static VehicleModel from(@NonNull final String value) {
        Strings.requireNotBlank(value);
        return new VehicleModel(value);
    }
}