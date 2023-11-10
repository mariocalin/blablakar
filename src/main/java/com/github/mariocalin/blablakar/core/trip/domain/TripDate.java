package com.github.mariocalin.blablakar.core.trip.domain;

import org.springframework.lang.NonNull;

import java.time.LocalDateTime;
import java.util.Objects;

public record TripDate(@NonNull LocalDateTime value) {
    public TripDate {
        Objects.requireNonNull(value);
    }
}
