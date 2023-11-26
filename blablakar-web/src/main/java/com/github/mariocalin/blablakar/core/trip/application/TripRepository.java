package com.github.mariocalin.blablakar.core.trip.application;

import com.github.mariocalin.blablakar.core.trip.domain.Trip;

public interface TripRepository {
    void create(Trip trip);
}
