package com.github.mariocalin.blablakar.core.trip.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.RequestSeatError;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripMother;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus;
import com.github.mariocalin.blablakar.core.trip.domain.event.SeatRequested;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQuery;
import com.github.mariocalin.blablakar.utils.ResultAssert;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.function.Function;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RequestSeatCommandHandlerTest {
  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
  private static final UserId USER_ID = UserId.generate();

  private final Trip trip = TripMother.tripOfSeats(2);
  private final RequestSeatCommand command = new RequestSeatCommand(trip.tripId(), USER_ID);
  private final QueryBus queryBus = mock(QueryBus.class);
  private final TripRepository tripRepository = mock(TripRepository.class);
  private final RequestSeatCommandHandler sut =
      new RequestSeatCommandHandler(queryBus, tripRepository, CLOCK);

  @Test
  void a_user_requests_a_seat_and_the_event_says_so() {
    givenTheUserExists(true);
    when(tripRepository.<RequestSeatError>update(eq(trip.tripId()), any()))
        .thenAnswer(call -> {
          final Function<Trip, Result<Trip, RequestSeatError>> change = call.getArgument(1);
          return Optional.of(change.apply(trip));
        });

    final var result = sut.handle(command);

    assertThat(ResultAssert.assertThat(result).isOk())
        .isEqualTo(
            Outcome.of(
                new TripSeatRequest(
                    USER_ID, OffsetDateTime.now(CLOCK), TripSeatRequestStatus.REQUESTED),
                new SeatRequested(trip.tripId(), trip.ownerId(), USER_ID)));
  }

  @Test
  void the_user_must_exist() {
    givenTheUserExists(false);

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(RequestSeatCommandHandlerError.USER_DOES_NOT_EXIST);
    verifyNoInteractions(tripRepository);
  }

  @Test
  void the_trip_must_exist() {
    givenTheUserExists(true);
    when(tripRepository.<RequestSeatError>update(eq(trip.tripId()), any()))
        .thenReturn(Optional.empty());

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(RequestSeatCommandHandlerError.TRIP_DOES_NOT_EXIST);
  }

  @ParameterizedTest
  @EnumSource
  void the_errors_of_the_trip_are_returned(final RequestSeatError error) {
    givenTheUserExists(true);
    when(tripRepository.<RequestSeatError>update(eq(trip.tripId()), any()))
        .thenReturn(Optional.of(Result.error(error)));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(RequestSeatCommandHandlerError.valueOf(error.name()));
  }

  private void givenTheUserExists(final boolean exists) {
    when(queryBus.handle(new UserExistsQuery(USER_ID))).thenReturn(exists);
  }
}
