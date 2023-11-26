package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import org.springframework.lang.NonNull;

import java.util.Objects;

public record LocationResource(@NonNull Double latitude, @NonNull Double longitude) {

    public LocationResource {
        Objects.requireNonNull(latitude);
        Objects.requireNonNull(longitude);
    }
}
