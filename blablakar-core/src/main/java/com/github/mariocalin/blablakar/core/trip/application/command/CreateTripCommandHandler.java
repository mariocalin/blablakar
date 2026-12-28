package com.github.mariocalin.blablakar.core.trip.application.command;

import static com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommandHandlerError.*;
import static java.util.Objects.requireNonNullElse;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.CreateTripError;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQuery;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleSeatsByIdAndOwnerIdQuery;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Optional;

public class CreateTripCommandHandler
    implements CommandHandler<CreateTripCommand, Trip, CreateTripCommandHandlerError> {
  private final QueryBus queryBus;
  private final TripRepository tripRepository;
  private final Clock clock;

  public CreateTripCommandHandler(
      final QueryBus queryBus, final TripRepository tripRepository, final Clock clock) {
    this.queryBus = queryBus;
    this.tripRepository = tripRepository;
    this.clock = clock;
  }

  @Override
  public Result<Outcome<Trip>, CreateTripCommandHandlerError> handle(
      final CreateTripCommand command) {
    if (doesOwnerNotExist(command.ownerId())) {
      return Result.error(OWNER_DOES_NOT_EXIST);
    }

    final Optional<Integer> vehicleSeats =
        this.queryBus.handle(
            new FindVehicleSeatsByIdAndOwnerIdQuery(command.vehicleId(), command.ownerId()));

    if (vehicleSeats.isEmpty()) {
      return Result.error(VEHICLE_NOT_OWNER);
    }

    final int tripSeats = requireNonNullElse(command.seats(), vehicleSeats.get());
    if (hasMoreSeatsThanTheVehicle(tripSeats, vehicleSeats.get())) {
      return Result.error(SEATS_EXCEED_VEHICLE);
    }

    final Result<Trip, CreateTripError> creation =
        Trip.create(
            TripId.generate(),
            command.ownerId(),
            command.vehicleId(),
            command.tripName(),
            command.tripDate(),
            command.origin(),
            command.destination(),
            tripSeats,
            OffsetDateTime.now(this.clock));

    return switch (creation) {
      case Result.Ok(final var trip) -> {
        this.tripRepository.create(trip);
        yield Result.ok(Outcome.of(trip));
      }
      case Result.Err(final var error) -> Result.error(mapError(error));
    };
  }

  private CreateTripCommandHandlerError mapError(final CreateTripError error) {
    return switch (error) {
      case DATE_IS_PAST -> CreateTripCommandHandlerError.DATE_IS_PAST;
    };
  }

  private boolean hasMoreSeatsThanTheVehicle(final int tripSeats, final int vehicleSeats) {
    return tripSeats > vehicleSeats;
  }

  private boolean doesOwnerNotExist(final UserId ownerId) {
    return !this.queryBus.handle(new UserExistsQuery(ownerId));
  }
}
