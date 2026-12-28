package com.github.mariocalin.blablakar.core.trip.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.LocationMother;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQuery;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleSeatsByIdAndOwnerIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.utils.ResultAssert;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class CreateTripCommandHandlerTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
  private static final OffsetDateTime NEXT_WEEK = OffsetDateTime.now(CLOCK).plusDays(7);

  private final QueryBus queryBus = mock(QueryBus.class);
  private final TripRepository tripRepository = mock(TripRepository.class);
  private final CreateTripCommandHandler sut =
      new CreateTripCommandHandler(queryBus, tripRepository, CLOCK);

  @Test
  void a_new_trip_has_the_data_of_the_command_and_the_seats_of_the_vehicle() {
    final var command = commandWith(NEXT_WEEK);
    givenTheOwnerExists(command, true);
    givenTheSeatsOfTheVehicleAre(command, Optional.of(4));

    final var result = sut.handle(command);

    final var trip = ResultAssert.assertThat(result).isOk().value();
    assertThat(trip.date()).isEqualTo(command.tripDate());
    assertThat(trip.ownerId()).isEqualTo(command.ownerId());
    assertThat(trip.vehicleId()).isEqualTo(command.vehicleId());
    assertThat(trip.name()).isEqualTo(command.tripName());
    assertThat(trip.origin()).isEqualTo(command.origin());
    assertThat(trip.destination()).isEqualTo(command.destination());
    assertThat(trip.availableSeats()).isEqualTo(4);
    verify(tripRepository).create(trip);
  }

  @Test
  void a_trip_can_have_fewer_seats_than_the_vehicle() {
    final var command = commandWith(NEXT_WEEK, 2);
    givenTheOwnerExists(command, true);
    givenTheSeatsOfTheVehicleAre(command, Optional.of(4));

    final var result = sut.handle(command);

    final var trip = ResultAssert.assertThat(result).isOk().value();
    assertThat(trip.availableSeats()).isEqualTo(2);
    verify(tripRepository).create(trip);
  }

  @Test
  void a_trip_cannot_have_more_seats_than_the_vehicle() {
    final var command = commandWith(NEXT_WEEK, 5);
    givenTheOwnerExists(command, true);
    givenTheSeatsOfTheVehicleAre(command, Optional.of(4));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(CreateTripCommandHandlerError.SEATS_EXCEED_VEHICLE);
    verifyNoInteractions(tripRepository);
  }

  @Test
  void the_owner_must_exist() {
    final var command = commandWith(NEXT_WEEK);
    givenTheOwnerExists(command, false);

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(CreateTripCommandHandlerError.OWNER_DOES_NOT_EXIST);
    verifyNoInteractions(tripRepository);
  }

  @Test
  void the_vehicle_must_belong_to_the_owner() {
    final var command = commandWith(NEXT_WEEK);
    givenTheOwnerExists(command, true);
    givenTheSeatsOfTheVehicleAre(command, Optional.empty());

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(CreateTripCommandHandlerError.VEHICLE_NOT_OWNER);
    verifyNoInteractions(tripRepository);
  }

  @Test
  void a_trip_cannot_be_in_the_past() {
    final var command = commandWith(OffsetDateTime.now(CLOCK).minusDays(2));
    givenTheOwnerExists(command, true);
    givenTheSeatsOfTheVehicleAre(command, Optional.of(4));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(CreateTripCommandHandlerError.DATE_IS_PAST);
    verifyNoInteractions(tripRepository);
  }

  private static CreateTripCommand commandWith(final OffsetDateTime date) {
    return commandWith(date, null);
  }

  private static CreateTripCommand commandWith(
      final OffsetDateTime date, final @Nullable Integer seats) {
    return new CreateTripCommand(
        UserId.generate(),
        VehicleId.generate(),
        new TripDate(date),
        LocationMother.create(),
        LocationMother.create(),
        new TripName("This is a trip sample"),
        seats);
  }

  private void givenTheOwnerExists(final CreateTripCommand command, final boolean exists) {
    when(queryBus.handle(new UserExistsQuery(command.ownerId()))).thenReturn(exists);
  }

  private void givenTheSeatsOfTheVehicleAre(
      final CreateTripCommand command, final Optional<Integer> seats) {
    when(queryBus.handle(
            new FindVehicleSeatsByIdAndOwnerIdQuery(command.vehicleId(), command.ownerId())))
        .thenReturn(seats);
  }
}
