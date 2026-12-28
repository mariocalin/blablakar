package com.github.mariocalin.blablakar.core.trip.application.command;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.RequestSeatError;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;
import com.github.mariocalin.blablakar.core.trip.domain.event.SeatRequested;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQuery;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;

public class RequestSeatCommandHandler
    implements CommandHandler<RequestSeatCommand, TripSeatRequest, RequestSeatCommandHandlerError> {
  private final QueryBus queryBus;
  private final TripRepository tripRepository;
  private final Clock clock;

  public RequestSeatCommandHandler(
      final QueryBus queryBus, final TripRepository tripRepository, final Clock clock) {
    this.queryBus = queryBus;
    this.tripRepository = tripRepository;
    this.clock = clock;
  }

  @Override
  public Result<Outcome<TripSeatRequest>, RequestSeatCommandHandlerError> handle(
      final RequestSeatCommand command) {
    if (doesUserNotExist(command.userId())) {
      return Result.error(RequestSeatCommandHandlerError.USER_DOES_NOT_EXIST);
    }

    final Optional<Result<Trip, RequestSeatError>> change =
        this.tripRepository.update(
            command.tripId(),
            trip -> trip.requestForASeat(command.userId(), OffsetDateTime.now(this.clock)));

    if (change.isEmpty()) {
      return Result.error(RequestSeatCommandHandlerError.TRIP_DOES_NOT_EXIST);
    }

    return switch (change.get()) {
      case Result.Ok(final var trip) ->
          Result.ok(
              Outcome.of(
                  trip.seatRequestOf(command.userId()).orElseThrow(),
                  new SeatRequested(trip.tripId(), trip.ownerId(), command.userId())));
      case Result.Err(final var error) -> Result.error(mapError(error));
    };
  }

  private RequestSeatCommandHandlerError mapError(final RequestSeatError error) {
    return switch (error) {
      case OWNER_CANNOT_REQUEST -> RequestSeatCommandHandlerError.OWNER_CANNOT_REQUEST;
      case TRIP_NOT_PENDING -> RequestSeatCommandHandlerError.TRIP_NOT_PENDING;
      case DATE_IS_PAST -> RequestSeatCommandHandlerError.DATE_IS_PAST;
      case USER_ALREADY_REQUESTED -> RequestSeatCommandHandlerError.USER_ALREADY_REQUESTED;
      case NO_SEATS_AVAILABLE -> RequestSeatCommandHandlerError.NO_SEATS_AVAILABLE;
    };
  }

  private boolean doesUserNotExist(final UserId userId) {
    return !this.queryBus.handle(new UserExistsQuery(userId));
  }
}
