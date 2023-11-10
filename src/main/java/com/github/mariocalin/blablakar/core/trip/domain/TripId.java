package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import org.springframework.lang.NonNull;

import java.util.Objects;

public record TripId(Identifier value) {

    public TripId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static TripId from(@NonNull final String tripId) {
        return new TripId(IdentifierProvider.from(tripId));
    }

}

