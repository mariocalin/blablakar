package com.github.mariocalin.blablakar.core.vehicle.application;

import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.DateProvider;
import com.github.mariocalin.blablakar.core.user.UserMother;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.vehicle.VehicleMother;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommand;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandler;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.utils.CommandResultAssert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CreateVehicleCommandHandlerTest {
    private static final User SOME_USER = UserMother.createUser();
    private static final LocalDate TODAY = LocalDate.now();
    private final VehicleRepository vehicleRepository;
    private final QueryBus queryBus;
    private final CreateVehicleCommandHandler sut;
    private final DateProvider dateProvider;

    CreateVehicleCommandHandlerTest() {
        this.vehicleRepository = mock(VehicleRepository.class);
        this.dateProvider = mock(DateProvider.class);
        this.queryBus = mock(QueryBus.class);

        this.sut = new CreateVehicleCommandHandler(this.vehicleRepository, this.dateProvider, this.queryBus);
    }

    @AfterEach
    void mockReset() {
        reset(this.vehicleRepository, this.queryBus);
    }

    @BeforeEach
    void setMock() {
        when(this.dateProvider.now()).thenReturn(TODAY);
    }

    @Test
    void should_create_vehicle() {
        // Arrange
        final CreateVehicleCommand command = CreateVehicleCommandMother.create();
        when(this.queryBus.handle(new FindUserByIdQuery(command.ownerId()))).thenReturn(Optional.of(SOME_USER));
        when(vehicleRepository.findByLicensePlate(command.licensePlate())).thenReturn(Optional.empty());

        // Act
        final var result = sut.handle(command);

        // Assert
        CommandResultAssert.assertThat(result).isSuccess();

        final var savedVehicle = result.getSuccessValue();

        assertThat(savedVehicle.getOwnerId()).isEqualTo(command.ownerId());
        assertThat(savedVehicle.getModel()).isEqualTo(command.model());
        assertThat(savedVehicle.getLicensePlate()).isEqualTo(command.licensePlate());
        assertThat(savedVehicle.getSeats()).isEqualTo(command.seats());
        assertThat(savedVehicle.getRegistrationDate()).isEqualTo(command.registrationDate());

        // Verify
        verify(this.vehicleRepository).save(savedVehicle);
        verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId()));
        verify(this.vehicleRepository).findByLicensePlate(command.licensePlate());
    }

    @Test
    void should_create_vehicle_without_registration_date() {
        // Arrange
        final CreateVehicleCommand command = CreateVehicleCommandMother.createWithoutRegistrationDate();
        when(this.queryBus.handle(new FindUserByIdQuery(command.ownerId()))).thenReturn(Optional.of(SOME_USER));
        when(vehicleRepository.findByLicensePlate(command.licensePlate())).thenReturn(Optional.empty());

        // Act
        final var result = sut.handle(command);

        // Assert
        CommandResultAssert.assertThat(result).isSuccess();

        final var savedVehicle = result.getSuccessValue();

        assertThat(savedVehicle.getOwnerId()).isEqualTo(command.ownerId());
        assertThat(savedVehicle.getModel()).isEqualTo(command.model());
        assertThat(savedVehicle.getLicensePlate()).isEqualTo(command.licensePlate());
        assertThat(savedVehicle.getSeats()).isEqualTo(command.seats());
        assertThat(savedVehicle.getRegistrationDate()).isEqualTo(VehicleRegistrationDate.from(TODAY));

        // Verify
        verify(this.vehicleRepository).save(savedVehicle);
        verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId()));
        verify(this.vehicleRepository).findByLicensePlate(command.licensePlate());
    }

    @Test
    void should_not_create_vehicle_when_owner_is_not_found() {
        // Arrange
        final CreateVehicleCommand command = CreateVehicleCommandMother.create();
        when(this.queryBus.handle(new FindUserByIdQuery(command.ownerId()))).thenReturn(Optional.empty());

        // Act
        final var result = sut.handle(command);

        // Assert
        CommandResultAssert.assertThat(result).isError(CreateVehicleCommandHandlerError.OWNER_DOES_NOT_EXISTS);

        // Verify
        verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId()));
        verifyNoInteractions(this.vehicleRepository);
    }

    @Test
    void should_not_allow_to_create_a_vehicle_with_duplicated_plate() {
        // Arrange
        final var vehicle = VehicleMother.createVehicle();
        final CreateVehicleCommand command =
                new CreateVehicleCommand(vehicle.getOwnerId(), vehicle.getModel(), vehicle.getSeats(), vehicle.getLicensePlate(),
                        vehicle.getRegistrationDate());

        when(this.queryBus.handle(new FindUserByIdQuery(vehicle.getOwnerId()))).thenReturn(Optional.of(SOME_USER));
        when(vehicleRepository.findByLicensePlate(command.licensePlate())).thenReturn(
                Optional.of(vehicle.withLicensePlate(command.licensePlate())));

        // Act
        final var result = sut.handle(command);

        // Assert
        CommandResultAssert.assertThat(result).isError(CreateVehicleCommandHandlerError.LICENSE_PLATE_ALREADY_EXISTS);

        // Verify
        verify(this.vehicleRepository, times(0)).save(any());
        verify(this.queryBus).handle(new FindUserByIdQuery(command.ownerId()));
        verify(this.vehicleRepository).findByLicensePlate(command.licensePlate());
    }

}
