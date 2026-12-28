package com.github.mariocalin.blablakar.core.vehicle.application.command;

import static com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError.LICENSE_PLATE_ALREADY_EXISTS;
import static com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError.OWNER_DOES_NOT_EXIST;
import static com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError.REGISTRATION_DATE_IS_FUTURE;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQuery;
import com.github.mariocalin.blablakar.core.vehicle.application.CreateVehicleError;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;

public class CreateVehicleCommandHandler
    implements CommandHandler<CreateVehicleCommand, Vehicle, CreateVehicleCommandHandlerError> {
  private final VehicleRepository repository;
  private final Clock clock;
  private final QueryBus queryBus;

  public CreateVehicleCommandHandler(
      final VehicleRepository repository, final Clock clock, final QueryBus queryBus) {
    this.repository = repository;
    this.clock = clock;
    this.queryBus = queryBus;
  }

  @Override
  public Result<Outcome<Vehicle>, CreateVehicleCommandHandlerError> handle(
      final CreateVehicleCommand command) {
    // Ensure owner exists
    if (doesOwnerNotExist(command.ownerId())) {
      return Result.error(OWNER_DOES_NOT_EXIST);
    }

    // Check the registration date is not in the future
    final LocalDate today = LocalDate.now(this.clock);
    final VehicleRegistrationDate registrationDate =
        Optional.ofNullable(command.registrationDate())
            .orElseGet(() -> VehicleRegistrationDate.from(today));
    if (registrationDate.isAfter(today)) {
      return Result.error(REGISTRATION_DATE_IS_FUTURE);
    }

    // Check license plate is not registered
    if (doesLicensePlateAlreadyExist(command.licensePlate())) {
      return Result.error(LICENSE_PLATE_ALREADY_EXISTS);
    }

    // Create a new vehicle instance
    final Vehicle vehicle =
        new Vehicle(
            VehicleId.generate(),
            command.ownerId(),
            command.model(),
            command.seats(),
            registrationDate,
            command.licensePlate());

    // Save the vehicle into the repository
    return switch (repository.create(vehicle)) {
      case Result.Ok(final var createdVehicle) -> Result.ok(Outcome.of(createdVehicle));
      case Result.Err(final var error) -> Result.error(mapError(error));
    };
  }

  private CreateVehicleCommandHandlerError mapError(final CreateVehicleError error) {
    return switch (error) {
      case LICENSE_PLATE_ALREADY_EXISTS -> LICENSE_PLATE_ALREADY_EXISTS;
    };
  }

  private boolean doesLicensePlateAlreadyExist(final LicensePlate licensePlate) {
    return this.repository.findByLicensePlate(licensePlate).isPresent();
  }

  private boolean doesOwnerNotExist(final UserId ownerId) {
    return !this.queryBus.handle(new UserExistsQuery(ownerId));
  }
}
