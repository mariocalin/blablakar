package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

import java.time.LocalDate;
import java.util.Objects;

public class VehicleRegistrationDate extends ValueObject<LocalDate> {

    private VehicleRegistrationDate(final LocalDate value) {
        super(value);
    }

    public static VehicleRegistrationDate from(@NonNull final LocalDate value) {
        Objects.requireNonNull(value, "VehicleRegistrationDate value cannot be null");
        return new VehicleRegistrationDate(value);
    }
}
