package com.github.mariocalin.blablakar.core.vehicle;

import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.*;

import java.time.LocalDate;

public class VehicleMother {
    public static Vehicle createVehicle() {
        final VehicleId id = new VehicleId(IdentifierProvider.provide());
        final UserId ownerId = new UserId(IdentifierProvider.provide());
        final VehicleModel model = VehicleModel.from("Tesla Model 3");
        final VehicleSeats seats = VehicleSeats.from(5);
        final VehicleRegistrationDate registrationDate = VehicleRegistrationDate.from(LocalDate.now());
        final LicensePlate licensePlate = LicensePlate.from("ES1234ACS");

        return new Vehicle(id, ownerId, model, seats, registrationDate, licensePlate);
    }
}
