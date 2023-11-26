package com.github.mariocalin.blablakar.core.vehicle.domain;

import org.springframework.lang.NonNull;

import java.util.Objects;

public record VehicleSeats(Integer value) {

    public VehicleSeats {
        Objects.requireNonNull(value, "VehicleSeats value cannot be null");

        if (value < 0) {
            throw new IllegalArgumentException("Seats value must be greater than 0");
        }
    }

    public static VehicleSeats from(@NonNull final Integer value) {
        return new VehicleSeats(value);
    }

}
