package com.github.mariocalin.blablakar.core.vehicle.application.command;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import org.jspecify.annotations.Nullable;

public record CreateVehicleCommand(
    @Traced UserId ownerId,
    VehicleModel model,
    @Traced VehicleSeats seats,
    LicensePlate licensePlate,
    @Nullable VehicleRegistrationDate registrationDate)
    implements Command<Vehicle, CreateVehicleCommandHandlerError> {

  public CreateVehicleCommand {
    requireNonNull(ownerId, "ownerId must not be null");
    requireNonNull(model, "model must not be null");
    requireNonNull(seats, "seats must not be null");
    requireNonNull(licensePlate, "licensePlate must not be null");
  }
}
