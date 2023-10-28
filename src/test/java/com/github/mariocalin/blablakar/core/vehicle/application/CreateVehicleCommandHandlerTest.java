package com.github.mariocalin.blablakar.core.vehicle.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.user.UserMother;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.vehicle.VehicleMother;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommand;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandler;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.utils.CommandResultAssert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CreateVehicleCommandHandlerTest {

  private static final User SOME_USER = UserMother.createUser();

  private final VehicleRepository vehicleRepository;

  private final QueryBus queryBus;

  private final CreateVehicleCommandHandler sut;

  CreateVehicleCommandHandlerTest() {
    this.vehicleRepository = mock(VehicleRepository.class);
    this.queryBus = mock(QueryBus.class);

    this.sut = new CreateVehicleCommandHandler(this.vehicleRepository, this.queryBus);
  }

  @AfterEach
  void mockReset() {
    reset(this.vehicleRepository, this.queryBus);
  }

  @Test
  void should_create_vehicle() {
    // Arrange
    final var vehicle = VehicleMother.createVehicle();
    final CreateVehicleCommand command = this.createCommandFor(vehicle);
    when(this.queryBus.handle(new FindUserByIdQuery(vehicle.getOwnerId()))).thenReturn(Optional.of(SOME_USER));
    when(vehicleRepository.findByLicensePlate(command.licensePlate)).thenReturn(Optional.empty());

    // Act
    final var result = sut.handle(command);

    // Assert
    CommandResultAssert.assertThat(result).isSuccess();

    final var savedVehicle = result.getSuccessValue();

    assertThat(savedVehicle.getOwnerId()).isEqualTo(command.ownerId);
    assertThat(savedVehicle.getModel()).isEqualTo(command.model);
    assertThat(savedVehicle.getLicensePlate()).isEqualTo(command.licensePlate);
    assertThat(savedVehicle.getSeats()).isEqualTo(command.seats);
    assertThat(savedVehicle.getRegistrationDate()).isEqualTo(command.registrationDate);

    // Verify
    verify(this.vehicleRepository).save(savedVehicle);
    verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId));
    verify(this.vehicleRepository).findByLicensePlate(command.licensePlate);
  }

  @Test
  void should_not_create_vehicle_when_owner_is_not_found() {
    // Arrange
    final var vehicle = VehicleMother.createVehicle();
    final CreateVehicleCommand command = this.createCommandFor(vehicle);
    when(this.queryBus.handle(new FindUserByIdQuery(vehicle.getOwnerId()))).thenReturn(Optional.empty());

    // Act
    final var result = sut.handle(command);

    // Assert
    CommandResultAssert.assertThat(result).isError(CreateVehicleCommandHandlerError.OWNER_DOES_NOT_EXISTS);

    // Verify
    verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId));
    verifyNoInteractions(this.vehicleRepository);
  }

  @Test
  void should_not_allow_to_create_a_vehicle_with_duplicated_plate() {
    // Arrange
    final var vehicle = VehicleMother.createVehicle();
    final CreateVehicleCommand command = this.createCommandFor(vehicle);
    when(this.queryBus.handle(new FindUserByIdQuery(vehicle.getOwnerId()))).thenReturn(Optional.of(SOME_USER));
    when(vehicleRepository.findByLicensePlate(command.licensePlate))
        .thenReturn(Optional.of(vehicle.withLicensePlate(command.licensePlate)));

    // Act
    final var result = sut.handle(command);

    // Assert
    CommandResultAssert.assertThat(result).isError(CreateVehicleCommandHandlerError.LICENSE_PLATE_ALREADY_EXISTS);

    // Verify
    verify(this.vehicleRepository, times(0)).save(any());
    verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId));
    verify(this.vehicleRepository).findByLicensePlate(command.licensePlate);
  }

  private CreateVehicleCommand createCommandFor(final Vehicle vehicle) {
    return new CreateVehicleCommand(
        vehicle.getOwnerId(),
        vehicle.getModel(),
        vehicle.getSeats(),
        vehicle.getRegistrationDate(),
        vehicle.getLicensePlate());
  }
}
