package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import org.springframework.lang.NonNull;

import java.time.LocalDateTime;
import java.util.Objects;

public record TripResource(@NonNull String id, @NonNull String name, @NonNull LocalDateTime date, @NonNull LocationResource origin,
                           @NonNull LocationResource destination, @NonNull Integer seats, @NonNull String vehicleId) {

    public TripResource {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(origin, "origin must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        Objects.requireNonNull(seats, "seats must not be null");
        Objects.requireNonNull(vehicleId, "vehicleId must not be null");
    }
}
