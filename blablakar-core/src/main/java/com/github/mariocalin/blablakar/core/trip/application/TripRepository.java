package com.github.mariocalin.blablakar.core.trip.application;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import java.util.Optional;
import java.util.function.Function;

public interface TripRepository {
  void create(Trip trip);

  Optional<Trip> find(TripId tripId);

  /**
   * Changes a trip and stores it, unless the change returns an error. Nobody else can change the trip
   * until the use case ends, so two users cannot take the same seat at the same time.
   *
   * @return the result of the change, or empty if the trip does not exist
   */
  <E> Optional<Result<Trip, E>> update(TripId tripId, Function<Trip, Result<Trip, E>> change);
}
