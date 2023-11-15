package com.github.mariocalin.blablakar.core.trip.application.command;

import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.application.domain.LocationMother;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.user.UserMother;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.vehicle.VehicleMother;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleByIdAndOwnerIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.utils.CommandResultAssert;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.time.LocalDateTime;
import java.util.Optional;

import static com.github.mariocalin.blablakar.utils.CommandResultAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CreateTripCommandHandlerTest {
    private static final User SOME_USER = UserMother.createUser();
    private final CreateTripCommandHandler sut;
    private final QueryBus queryBus;
    private final TripRepository tripRepository;

    public CreateTripCommandHandlerTest() {
        this.queryBus = mock(QueryBus.class);
        this.tripRepository = mock(TripRepository.class);

        this.sut = new CreateTripCommandHandler(this.queryBus, this.tripRepository);
    }

    @AfterEach
    void mockReset() {
        reset(this.queryBus);
    }

    @Test
    void should_not_create_trip_when_owner_does_not_exist() {
        // Given
        final CreateTripCommand command = CreateTripCommandMother.create();
        final var queryWithOwnerId = new FindUserByIdQuery(command.ownerId());
        when(this.queryBus.handle(queryWithOwnerId)).thenReturn(Optional.empty());

        // When
        final var result = this.sut.handle(command);

        // Then
        assertThat(result).isError(CreateTripCommandHandlerError.OWNER_DOES_NOT_EXIST);
        verify(this.queryBus).handle(queryWithOwnerId);
        verifyNoInteractions(this.tripRepository);
    }

    @Test
    void should_not_create_trip_when_is_not_owner_of_vehicle() {
        // Given
        final CreateTripCommand command = CreateTripCommandMother.create();
        final var queryOwner = new FindUserByIdQuery(command.ownerId());
        when(this.queryBus.handle(queryOwner)).thenReturn(Optional.of(SOME_USER));
        final var queryVehicle = new FindVehicleByIdAndOwnerIdQuery(command.vehicleId(), command.ownerId());
        when(this.queryBus.handle(queryVehicle)).thenReturn(Optional.empty());

        // When
        final var result = this.sut.handle(command);

        // Then
        assertThat(result).isError(CreateTripCommandHandlerError.VEHICLE_NOT_OWNER);
        verify(this.queryBus).handle(queryOwner);
        verify(this.queryBus).handle(queryVehicle);
        verifyNoInteractions(this.tripRepository);
    }

    @Test
    void should_create_trip_with_vehicle_owner() {
        // Given
        final Vehicle vehicle = VehicleMother.createVehicle();
        final var tripDate = new TripDate(LocalDateTime.now());
        final var originLocation = LocationMother.create();
        final var desitnationLocation = LocationMother.create();
        final var tripName = new TripName("This is a trip sample");

        final var command =
                new CreateTripCommand(SOME_USER.getUserId(), vehicle.id(), tripDate, originLocation, desitnationLocation, tripName);

        final var queryOwner = new FindUserByIdQuery(command.ownerId());
        when(this.queryBus.handle(queryOwner)).thenReturn(Optional.of(SOME_USER));
        final var queryVehicle = new FindVehicleByIdAndOwnerIdQuery(command.vehicleId(), command.ownerId());
        when(this.queryBus.handle(queryVehicle)).thenReturn(Optional.of(vehicle));

        // When
        final var result = this.sut.handle(command);

        // Then
        CommandResultAssert.assertThat(result).isSuccess();

        final var trip = result.getSuccessValue();

        assertThat(trip.getDate()).isEqualTo(tripDate);
        assertThat(trip.getOwnerId()).isEqualTo(SOME_USER.getUserId());
        assertThat(trip.getVehicleId()).isEqualTo(vehicle.id());
        assertThat(trip.getName()).isEqualTo(tripName);
        assertThat(trip.getOrigin()).isEqualTo(originLocation);
        assertThat(trip.getDestination()).isEqualTo(desitnationLocation);

        verify(this.queryBus).handle(queryOwner);
        verify(this.queryBus).handle(queryVehicle);
        verify(this.tripRepository).create(trip);
    }

}
