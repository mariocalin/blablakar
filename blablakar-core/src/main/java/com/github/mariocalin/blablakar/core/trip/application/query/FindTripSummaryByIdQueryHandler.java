package com.github.mariocalin.blablakar.core.trip.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import java.util.Optional;

public class FindTripSummaryByIdQueryHandler
    implements QueryHandler<Optional<TripSummary>, FindTripSummaryByIdQuery> {

  private final TripRepository tripRepository;

  public FindTripSummaryByIdQueryHandler(final TripRepository tripRepository) {
    this.tripRepository = tripRepository;
  }

  @Override
  public Optional<TripSummary> handle(final FindTripSummaryByIdQuery query) {
    return this.tripRepository.find(query.tripId()).map(TripSummary::from);
  }
}
