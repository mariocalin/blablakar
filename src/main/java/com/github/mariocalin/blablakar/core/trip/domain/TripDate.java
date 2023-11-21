package com.github.mariocalin.blablakar.core.trip.domain;

import org.springframework.lang.NonNull;

import java.time.LocalDateTime;
import java.util.Objects;

public record TripDate(@NonNull LocalDateTime value) {
    public TripDate {
        Objects.requireNonNull(value);
    }

    public static TripDate from(@NonNull final LocalDateTime localDateTime) {
        return new TripDate(localDateTime);
    }
}
