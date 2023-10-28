package com.github.mariocalin.blablakar.core.vehicle.application.command;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import jakarta.validation.constraints.NotNull;

import static java.util.Objects.requireNonNull;

public class CreateVehicleCommand extends Command {

    public final UserId ownerId;

    public final VehicleModel model;

    public final VehicleSeats seats;

    public final VehicleRegistrationDate registrationDate;

    public final LicensePlate licensePlate;

    public CreateVehicleCommand(@NotNull final UserId ownerId, @NotNull final VehicleModel model, @NotNull final VehicleSeats seats,
                                @NotNull final VehicleRegistrationDate registrationDate, @NotNull final LicensePlate licensePlate) {
        this.ownerId = requireNonNull(ownerId, "ownerId must not be null");
        this.model = requireNonNull(model, "model must not be null");
        this.seats = requireNonNull(seats, "seats must not be null");
        this.registrationDate = requireNonNull(registrationDate, "registrationDate must not be null");
        this.licensePlate = requireNonNull(licensePlate, "licensePlate must not be null");
    }
}
