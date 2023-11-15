package com.github.mariocalin.blablakar.core.trip.infrastructure.persistence;

import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Component
public class InMemoryTripRepository implements TripRepository {

    private final Set<Trip> set;

    public InMemoryTripRepository() {
        this.set = Collections.synchronizedSet(new HashSet<>());
    }

    @Override
    public void create(final Trip trip) {
        if (set.contains(trip)) {
            throw new IllegalArgumentException("Trip already exists");
        }

        set.add(trip);
    }
}
