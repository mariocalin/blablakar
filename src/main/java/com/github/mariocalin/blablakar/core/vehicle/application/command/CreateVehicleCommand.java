package com.github.mariocalin.blablakar.core.vehicle.application.command;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.Optional;

import static java.util.Objects.requireNonNull;

public class CreateVehicleCommand extends Command {

    private final UserId ownerId;

    private final VehicleModel model;

    private final VehicleSeats seats;

    private final VehicleRegistrationDate registrationDate;

    private final LicensePlate licensePlate;

    public CreateVehicleCommand(@NonNull final UserId ownerId, @NonNull final VehicleModel model, @NonNull final VehicleSeats seats,
                                @NonNull final LicensePlate licensePlate, @Nullable final VehicleRegistrationDate registrationDate) {
        this.ownerId = requireNonNull(ownerId, "ownerId must not be null");
        this.model = requireNonNull(model, "model must not be null");
        this.seats = requireNonNull(seats, "seats must not be null");
        this.licensePlate = requireNonNull(licensePlate, "licensePlate must not be null");
        this.registrationDate = registrationDate;
    }

    public UserId ownerId() {
        return ownerId;
    }

    public VehicleModel model() {
        return model;
    }

    public VehicleSeats seats() {
        return seats;
    }

    public LicensePlate licensePlate() {
        return licensePlate;
    }

    public Optional<VehicleRegistrationDate> registrationDate() {
        return Optional.ofNullable(registrationDate);
    }
}
