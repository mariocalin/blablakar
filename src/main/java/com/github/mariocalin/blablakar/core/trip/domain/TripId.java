package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.shared.IdProvider;
import com.github.mariocalin.blablakar.core.shared.Identifier;
import org.springframework.lang.NonNull;

import java.util.UUID;

public class TripId extends Identifier {
    public TripId(final UUID value) {
        super(value);
    }

    public static TripId from(@NonNull final String userId) {
        return new TripId(IdProvider.from(userId));
    }
}

