package com.github.mariocalin.blablakar.core.vehicle.domain;

import org.springframework.lang.NonNull;

import java.time.LocalDate;
import java.util.Objects;

public record VehicleRegistrationDate(@NonNull LocalDate value) {

    public VehicleRegistrationDate {
        Objects.requireNonNull(value, "VehicleRegistrationDate value cannot be null");

    }

    public static VehicleRegistrationDate from(@NonNull final LocalDate value) {
        return new VehicleRegistrationDate(value);
    }
}
