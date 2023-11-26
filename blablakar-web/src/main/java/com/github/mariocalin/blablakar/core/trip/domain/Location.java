package com.github.mariocalin.blablakar.core.trip.domain;

import java.util.Objects;

public record Location(Double latitude, Double longitude) {

    public Location {
        Objects.requireNonNull(latitude, "latitude must not be null");
        Objects.requireNonNull(longitude, "longitude must not be null");
    }
}
