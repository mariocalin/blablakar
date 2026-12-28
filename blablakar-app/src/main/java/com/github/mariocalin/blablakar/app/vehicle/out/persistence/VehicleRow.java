package com.github.mariocalin.blablakar.app.vehicle.out.persistence;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** A row of the table of vehicles. */
@Table("vehicles")
record VehicleRow(
    @Id UUID id,
    UUID ownerId,
    String model,
    int seats,
    LocalDate registrationDate,
    String licensePlate) {

  static VehicleRow from(final Vehicle vehicle) {
    return new VehicleRow(
        vehicle.id().value(),
        vehicle.ownerId().value(),
        vehicle.model().value(),
        vehicle.seats().value(),
        vehicle.registrationDate().value(),
        vehicle.licensePlate().value());
  }

  Vehicle toVehicle() {
    return new Vehicle(
        new VehicleId(id),
        new UserId(ownerId),
        VehicleModel.from(model),
        VehicleSeats.from(seats),
        VehicleRegistrationDate.from(registrationDate),
        LicensePlate.from(licensePlate));
  }
}
