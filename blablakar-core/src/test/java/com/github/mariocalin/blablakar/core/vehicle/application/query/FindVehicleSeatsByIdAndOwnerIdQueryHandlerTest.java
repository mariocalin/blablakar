package com.github.mariocalin.blablakar.core.vehicle.application.query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.VehicleMother;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FindVehicleSeatsByIdAndOwnerIdQueryHandlerTest {

  private final VehicleRepository vehicleRepository = mock(VehicleRepository.class);
  private final FindVehicleSeatsByIdAndOwnerIdQueryHandler sut =
      new FindVehicleSeatsByIdAndOwnerIdQueryHandler(vehicleRepository);

  @Test
  void the_owner_gets_the_seats_of_the_vehicle() {
    final var vehicle = VehicleMother.createVehicle();
    when(vehicleRepository.find(vehicle.id())).thenReturn(Optional.of(vehicle));

    final var seats =
        sut.handle(new FindVehicleSeatsByIdAndOwnerIdQuery(vehicle.id(), vehicle.ownerId()));

    assertThat(seats).contains(vehicle.seats().value());
  }

  @Test
  void the_seats_of_a_vehicle_of_another_user_are_not_found() {
    final var vehicle = VehicleMother.createVehicle();
    when(vehicleRepository.find(vehicle.id())).thenReturn(Optional.of(vehicle));

    final var seats =
        sut.handle(new FindVehicleSeatsByIdAndOwnerIdQuery(vehicle.id(), UserId.generate()));

    assertThat(seats).isEmpty();
  }
}
