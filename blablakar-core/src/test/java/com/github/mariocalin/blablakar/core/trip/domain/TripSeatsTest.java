package com.github.mariocalin.blablakar.core.trip.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TripSeatsTest {

  @Test
  void changes_to_the_original_set_do_not_affect_the_requests() {
    final Set<TripSeatRequest> original = new HashSet<>();
    final var tripSeats = new TripSeats(2, original);

    original.add(seatRequest());

    assertThat(tripSeats.requests()).isEmpty();
  }

  @Test
  void requests_cannot_be_modified_from_outside() {
    final var tripSeats = new TripSeats(2, new HashSet<>());

    assertThatThrownBy(() -> tripSeats.requests().add(seatRequest()))
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  void a_trip_must_have_at_least_one_seat() {
    assertThatThrownBy(() -> new TripSeats(0, Set.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private static TripSeatRequest seatRequest() {
    return new TripSeatRequest(
        UserId.generate(),
        OffsetDateTime.of(2030, 1, 1, 10, 0, 0, 0, ZoneOffset.UTC),
        TripSeatRequestStatus.REQUESTED);
  }
}
