package com.github.mariocalin.blablakar.core.vehicle.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQuery;
import com.github.mariocalin.blablakar.core.vehicle.VehicleMother;
import com.github.mariocalin.blablakar.core.vehicle.application.CreateVehicleError;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import com.github.mariocalin.blablakar.utils.ResultAssert;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class CreateVehicleCommandHandlerTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC);
  private static final LocalDate TODAY = LocalDate.now(CLOCK);

  private final CreateVehicleCommand command =
      commandWith(VehicleRegistrationDate.from(TODAY.minusYears(1)));
  private final VehicleRepository vehicleRepository = mock(VehicleRepository.class);
  private final QueryBus queryBus = mock(QueryBus.class);
  private final CreateVehicleCommandHandler sut =
      new CreateVehicleCommandHandler(vehicleRepository, CLOCK, queryBus);

  @Test
  void a_new_vehicle_has_the_data_of_the_command() {
    givenTheOwnerExists(command, true);
    givenTheRepositoryCreatesTheVehicle();

    final var result = sut.handle(command);

    final var vehicle = ResultAssert.assertThat(result).isOk().value();
    assertThat(vehicle.ownerId()).isEqualTo(command.ownerId());
    assertThat(vehicle.model()).isEqualTo(command.model());
    assertThat(vehicle.licensePlate()).isEqualTo(command.licensePlate());
    assertThat(vehicle.seats()).isEqualTo(command.seats());
    assertThat(vehicle.registrationDate()).isEqualTo(command.registrationDate());
    verify(vehicleRepository).create(vehicle);
  }

  @Test
  void a_vehicle_without_a_registration_date_gets_the_current_date() {
    final var commandWithoutDate = commandWith(null);
    givenTheOwnerExists(commandWithoutDate, true);
    givenTheRepositoryCreatesTheVehicle();

    final var result = sut.handle(commandWithoutDate);

    final var vehicle = ResultAssert.assertThat(result).isOk().value();
    assertThat(vehicle.ownerId()).isEqualTo(commandWithoutDate.ownerId());
    assertThat(vehicle.model()).isEqualTo(commandWithoutDate.model());
    assertThat(vehicle.licensePlate()).isEqualTo(commandWithoutDate.licensePlate());
    assertThat(vehicle.seats()).isEqualTo(commandWithoutDate.seats());
    assertThat(vehicle.registrationDate()).isEqualTo(VehicleRegistrationDate.from(TODAY));
    verify(vehicleRepository).create(vehicle);
  }

  @Test
  void the_registration_date_can_be_the_current_date() {
    final var commandWithToday = commandWith(VehicleRegistrationDate.from(TODAY));
    givenTheOwnerExists(commandWithToday, true);
    givenTheRepositoryCreatesTheVehicle();

    final var result = sut.handle(commandWithToday);

    final var vehicle = ResultAssert.assertThat(result).isOk().value();
    assertThat(vehicle.registrationDate()).isEqualTo(VehicleRegistrationDate.from(TODAY));
  }

  @Test
  void the_registration_date_cannot_be_after_the_current_date() {
    final var commandWithTomorrow = commandWith(VehicleRegistrationDate.from(TODAY.plusDays(1)));
    givenTheOwnerExists(commandWithTomorrow, true);

    final var result = sut.handle(commandWithTomorrow);

    ResultAssert.assertThat(result)
        .isError(CreateVehicleCommandHandlerError.REGISTRATION_DATE_IS_FUTURE);
    verifyNoInteractions(vehicleRepository);
  }

  @Test
  void the_owner_must_exist() {
    givenTheOwnerExists(command, false);

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(CreateVehicleCommandHandlerError.OWNER_DOES_NOT_EXIST);
    verifyNoInteractions(vehicleRepository);
  }

  @Test
  void the_license_plate_cannot_belong_to_another_vehicle() {
    givenTheOwnerExists(command, true);
    when(vehicleRepository.findByLicensePlate(command.licensePlate()))
        .thenReturn(Optional.of(VehicleMother.createVehicle()));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result)
        .isError(CreateVehicleCommandHandlerError.LICENSE_PLATE_ALREADY_EXISTS);
    verify(vehicleRepository, never()).create(any());
  }

  @Test
  void the_vehicle_is_rejected_when_another_one_takes_the_plate_at_the_same_time() {
    givenTheOwnerExists(command, true);
    when(vehicleRepository.create(any()))
        .thenReturn(Result.error(CreateVehicleError.LICENSE_PLATE_ALREADY_EXISTS));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result)
        .isError(CreateVehicleCommandHandlerError.LICENSE_PLATE_ALREADY_EXISTS);
  }

  private static CreateVehicleCommand commandWith(
      final @Nullable VehicleRegistrationDate registrationDate) {
    return new CreateVehicleCommand(
        UserId.generate(),
        VehicleModel.from("Tesla Model 3"),
        VehicleSeats.from(5),
        LicensePlate.from("ES1234BCD"),
        registrationDate);
  }

  private void givenTheOwnerExists(final CreateVehicleCommand command, final boolean exists) {
    when(queryBus.handle(new UserExistsQuery(command.ownerId()))).thenReturn(exists);
  }

  private void givenTheRepositoryCreatesTheVehicle() {
    when(vehicleRepository.create(any()))
        .thenAnswer(invocation -> Result.ok(invocation.getArgument(0)));
  }
}
