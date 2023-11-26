package com.github.mariocalin.blablakar.core.vehicle.application;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommand;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;

import java.time.LocalDate;

class CreateVehicleCommandMother {

    static CreateVehicleCommand create() {
        final UserId ownerId = new UserId(Identifier.provide());
        final VehicleModel model = VehicleModel.from("Tesla Model 3");
        final VehicleSeats seats = VehicleSeats.from(5);
        final VehicleRegistrationDate registrationDate = VehicleRegistrationDate.from(LocalDate.now());
        final LicensePlate licensePlate = LicensePlate.from("ES1234ACS");

        return new CreateVehicleCommand(ownerId, model, seats, licensePlate, registrationDate);
    }

    public static CreateVehicleCommand createWithoutRegistrationDate() {
        final UserId ownerId = new UserId(Identifier.provide());
        final VehicleModel model = VehicleModel.from("Tesla Model 3");
        final VehicleSeats seats = VehicleSeats.from(5);
        final LicensePlate licensePlate = LicensePlate.from("ES1234ACS");

        return new CreateVehicleCommand(ownerId, model, seats, licensePlate, null);
    }
}
