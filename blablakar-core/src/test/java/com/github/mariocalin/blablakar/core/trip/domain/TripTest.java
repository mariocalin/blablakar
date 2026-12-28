package com.github.mariocalin.blablakar.core.trip.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.utils.ResultAssert;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import org.junit.jupiter.api.Test;

class TripTest {

  @Test
  void a_trip_without_requests_has_all_the_seats_available() {
    final var availableSeats = 3;

    final var trip = TripMother.tripOfSeats(availableSeats);

    assertThat(trip.tripSeats().maxSeats()).isEqualTo(availableSeats);
    assertThat(trip.tripSeats().availableSeats()).isEqualTo(availableSeats);
  }

  @Test
  void a_new_trip_has_all_the_seats_free() {
    final var date = OffsetDateTime.parse("2030-01-01T10:00:00+01:00");

    final var result = createTrip(TripDate.from(date), 3, date.minusDays(1));

    final var trip = ResultAssert.assertThat(result).isOk();
    assertThat(trip.date()).isEqualTo(TripDate.from(date));
    assertThat(trip.availableSeats()).isEqualTo(3);
    assertThat(trip.tripSeats().requests()).isEmpty();
  }

  @Test
  void a_new_trip_is_pending() {
    final var date = OffsetDateTime.parse("2030-01-01T10:00:00+01:00");

    final var result = createTrip(TripDate.from(date), 3, date.minusDays(1));

    assertThat(ResultAssert.assertThat(result).isOk().status()).isEqualTo(TripStatus.PENDING);
  }

  @Test
  void a_new_trip_cannot_be_in_the_past() {
    final var date = OffsetDateTime.parse("2030-01-01T10:00:00+01:00");

    final var result = createTrip(TripDate.from(date), 3, date.plusMinutes(1));

    ResultAssert.assertThat(result).isError(CreateTripError.DATE_IS_PAST);
  }

  @Test
  void a_new_trip_cannot_start_at_the_current_moment() {
    final var date = OffsetDateTime.parse("2030-01-01T10:00:00+01:00");

    final var result = createTrip(TripDate.from(date), 3, date);

    ResultAssert.assertThat(result).isError(CreateTripError.DATE_IS_PAST);
  }

  @Test
  void a_seat_request_takes_one_of_the_available_seats() {
    final var availableSeats = 2;
    final var trip = TripMother.tripOfSeats(availableSeats);
    final var userRequestingSeat = UserId.generate();
    final var requestDate = OffsetDateTime.now(ZoneOffset.UTC);

    final var result = trip.requestForASeat(userRequestingSeat, requestDate);

    final var expectedSeatRequest =
        new TripSeatRequest(userRequestingSeat, requestDate, TripSeatRequestStatus.REQUESTED);
    final var tripWithASeat = ResultAssert.assertThat(result).isOk();
    assertThat(tripWithASeat.tripSeats().requests()).contains(expectedSeatRequest);
    assertThat(tripWithASeat.availableSeats()).isEqualTo(1);
  }

  @Test
  void a_user_cannot_request_a_seat_twice() {
    final var userRequestingSeat = UserId.generate();
    final var requestDate = OffsetDateTime.now(ZoneOffset.UTC);
    final var availableSeats = 2;
    final var trip =
        ResultAssert.assertThat(
                TripMother.tripOfSeats(availableSeats)
                    .requestForASeat(userRequestingSeat, requestDate))
            .isOk();

    final var result = trip.requestForASeat(userRequestingSeat, requestDate.plusDays(2));

    ResultAssert.assertThat(result).isError(RequestSeatError.USER_ALREADY_REQUESTED);
  }

  @Test
  void the_owner_cannot_request_a_seat_in_the_trip() {
    final var trip = TripMother.tripOfSeats(2);

    final var result = trip.requestForASeat(trip.ownerId(), OffsetDateTime.now(ZoneOffset.UTC));

    ResultAssert.assertThat(result).isError(RequestSeatError.OWNER_CANNOT_REQUEST);
  }

  @Test
  void a_seat_cannot_be_requested_in_a_completed_trip() {
    final var trip = TripMother.completedTrip();

    final var result = trip.requestForASeat(UserId.generate(), OffsetDateTime.now(ZoneOffset.UTC));

    ResultAssert.assertThat(result).isError(RequestSeatError.TRIP_NOT_PENDING);
  }

  @Test
  void a_seat_cannot_be_requested_when_the_date_of_the_trip_has_passed() {
    final var trip = TripMother.tripOfSeats(2);

    final var result = trip.requestForASeat(UserId.generate(), trip.date().value());

    ResultAssert.assertThat(result).isError(RequestSeatError.DATE_IS_PAST);
  }

  @Test
  void a_rejected_user_cannot_request_a_seat_again() {
    final var user = UserId.generate();
    final var now = OffsetDateTime.now(ZoneOffset.UTC);
    final var rejected = new TripSeatRequest(user, now, TripSeatRequestStatus.REJECTED);
    final var trip = TripMother.tripOfSeats(new TripSeats(2, Set.of(rejected)));

    final var result = trip.requestForASeat(user, now);

    ResultAssert.assertThat(result).isError(RequestSeatError.USER_ALREADY_REQUESTED);
  }

  @Test
  void a_seat_cannot_be_requested_in_a_full_trip() {
    final var trip = TripMother.tripOfSeats(seatsWithRequest(1, TripSeatRequestStatus.ACCEPTED));

    final var result = trip.requestForASeat(UserId.generate(), OffsetDateTime.now(ZoneOffset.UTC));

    ResultAssert.assertThat(result).isError(RequestSeatError.NO_SEATS_AVAILABLE);
  }

  @Test
  void pending_requests_take_seats() {
    final var trip = TripMother.tripOfSeats(seatsWithRequest(1, TripSeatRequestStatus.REQUESTED));

    final var result = trip.requestForASeat(UserId.generate(), OffsetDateTime.now(ZoneOffset.UTC));

    ResultAssert.assertThat(result).isError(RequestSeatError.NO_SEATS_AVAILABLE);
  }

  @Test
  void rejected_requests_do_not_take_seats() {
    final var trip = TripMother.tripOfSeats(seatsWithRequest(1, TripSeatRequestStatus.REJECTED));

    final var result = trip.requestForASeat(UserId.generate(), OffsetDateTime.now(ZoneOffset.UTC));

    assertThat(ResultAssert.assertThat(result).isOk().tripSeats().requests()).hasSize(2);
  }

  private static Result<Trip, CreateTripError> createTrip(
      final TripDate date, final int seats, final OffsetDateTime now) {
    return Trip.create(
        TripId.generate(),
        UserId.generate(),
        VehicleId.generate(),
        new TripName("Test trip"),
        date,
        LocationMother.create(),
        LocationMother.create(),
        seats,
        now);
  }

  private static TripSeats seatsWithRequest(
      final int maxSeats, final TripSeatRequestStatus status) {
    final var request =
        new TripSeatRequest(UserId.generate(), OffsetDateTime.now(ZoneOffset.UTC), status);
    return new TripSeats(maxSeats, Set.of(request));
  }
}
