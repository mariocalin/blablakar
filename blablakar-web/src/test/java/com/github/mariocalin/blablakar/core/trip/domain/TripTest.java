package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class TripTest {

    @Test
    void create_trip_with_available_seats() {
        final var availableSeats = 3;
        final var trip = TripMother.tripOfSeats(availableSeats);
        assertThat(trip.getCountAvailableSeats()).isEqualTo(availableSeats);
    }

    @Test
    void request_a_seat_in_trip_with_available_seats() {
        final var availableSeats = 2;
        final var trip = TripMother.tripOfSeats(availableSeats);

        final var userRequestingSeat = new UserId(Identifier.provide());
        final var requestDate = LocalDateTime.now();

        trip.requestForASeat(userRequestingSeat, requestDate);
        assertThat(trip.getCountAvailableSeats()).isEqualTo(2);
    }

}
