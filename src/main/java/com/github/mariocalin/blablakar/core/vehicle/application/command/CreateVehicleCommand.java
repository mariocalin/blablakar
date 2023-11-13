package com.github.mariocalin.blablakar.core.vehicle.application.command;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import static java.util.Objects.requireNonNull;

public record CreateVehicleCommand(@NonNull UserId ownerId, @NonNull VehicleModel model, @NonNull VehicleSeats seats,
                                   @NonNull LicensePlate licensePlate, @Nullable VehicleRegistrationDate registrationDate)
        implements Command {

    public CreateVehicleCommand {
        requireNonNull(ownerId, "ownerId must not be null");
        requireNonNull(model, "model must not be null");
        requireNonNull(seats, "seats must not be null");
        requireNonNull(licensePlate, "licensePlate must not be null");
    }

}
