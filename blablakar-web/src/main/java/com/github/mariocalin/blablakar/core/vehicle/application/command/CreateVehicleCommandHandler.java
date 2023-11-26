package com.github.mariocalin.blablakar.core.vehicle.application.command;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.DateProvider;
import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError.LICENSE_PLATE_ALREADY_EXISTS;
import static com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError.OWNER_DOES_NOT_EXISTS;

@Component
public class CreateVehicleCommandHandler implements CommandHandler<CreateVehicleCommand, Vehicle, CreateVehicleCommandHandlerError> {
    private final VehicleRepository repository;
    private final DateProvider dateProvider;
    private final QueryBus queryBus;

    public CreateVehicleCommandHandler(final VehicleRepository repository, final DateProvider dateProvider, final QueryBus queryBus) {
        this.repository = repository;
        this.dateProvider = dateProvider;
        this.queryBus = queryBus;
    }

    @Override
    public CommandResult<Vehicle, CreateVehicleCommandHandlerError> handle(final CreateVehicleCommand command) {
        // Ensure owner exists
        if (doesOwnerExist(command.ownerId())) {
            return CommandResult.error(OWNER_DOES_NOT_EXISTS);
        }

        // Check license plate is not registered
        if (doesLicensePlateAlreadyExist(command.licensePlate())) {
            return CommandResult.error(LICENSE_PLATE_ALREADY_EXISTS);
        }

        // Create a new vehicle instance
        final Vehicle vehicle = new Vehicle(new VehicleId(Identifier.provide()), command.ownerId(), command.model(), command.seats(),
                Optional.ofNullable(command.registrationDate()).orElseGet(() -> VehicleRegistrationDate.from(dateProvider.now())),
                command.licensePlate());

        // Save the vehicle into the repository
        repository.save(vehicle);

        // Return an ok result
        return CommandResult.ok(vehicle);
    }

    private boolean doesLicensePlateAlreadyExist(final LicensePlate licensePlate) {
        return this.repository.findByLicensePlate(licensePlate).isPresent();
    }

    private boolean doesOwnerExist(final UserId ownerId) {
        return this.queryBus.handle(new FindUserByIdQuery(ownerId)).isEmpty();
    }
}
