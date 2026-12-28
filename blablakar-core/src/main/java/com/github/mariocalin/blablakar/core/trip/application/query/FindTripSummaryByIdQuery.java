package com.github.mariocalin.blablakar.core.trip.application.query;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import java.util.Optional;

/** Finds the summary of a trip, for the features that refer to a trip. */
public record FindTripSummaryByIdQuery(TripId tripId) implements Query<Optional<TripSummary>> {

  public FindTripSummaryByIdQuery {
    requireNonNull(tripId, "tripId must not be null");
  }
}
