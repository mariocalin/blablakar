package com.github.mariocalin.blablakar.core.trip.application.query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary.Place;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripMother;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FindTripSummaryByIdQueryHandlerTest {

  private final TripRepository tripRepository = mock(TripRepository.class);
  private final FindTripSummaryByIdQueryHandler sut =
      new FindTripSummaryByIdQueryHandler(tripRepository);

  @Test
  void the_summary_has_the_name_the_date_and_the_places_of_the_trip() {
    final var trip = TripMother.tripOfSeats(2);
    when(tripRepository.find(trip.tripId())).thenReturn(Optional.of(trip));

    final var summary = sut.handle(new FindTripSummaryByIdQuery(trip.tripId()));

    assertThat(summary)
        .contains(
            new TripSummary(
                trip.name().value(),
                trip.date().value(),
                new Place(trip.origin().latitude(), trip.origin().longitude()),
                new Place(trip.destination().latitude(), trip.destination().longitude())));
  }

  @Test
  void a_trip_that_does_not_exist_has_no_summary() {
    final var tripId = TripId.generate();
    when(tripRepository.find(tripId)).thenReturn(Optional.empty());

    final var summary = sut.handle(new FindTripSummaryByIdQuery(tripId));

    assertThat(summary).isEmpty();
  }
}
