package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.shared.web.WrongParametersException;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommand;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleByIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.Optional;

@RestController
public class VehicleController extends RestBaseController implements VehicleEndpoint {

    private final VehicleResourceMapper vehicleResourceMapper;

    protected VehicleController(final QueryBus queryBus, final CommandBus commandBus, final VehicleResourceMapper vehicleResourceMapper) {
        super(queryBus, commandBus);
        this.vehicleResourceMapper = vehicleResourceMapper;
    }

    @Override
    public ResponseEntity<VehicleResource> createVehicle(final CreateVehicleRequest request) {
        final var createVehicleCommand =
                new CreateVehicleCommand(UserId.from(currentUser().getUserId()), VehicleModel.from(request.model()),
                        VehicleSeats.from(request.seats()), LicensePlate.from(request.licensePlate()),
                        Optional.ofNullable(request.registrationDate()).map(VehicleRegistrationDate::from).orElse(null));

        final CommandResult<Vehicle, CreateVehicleCommandHandlerError> result = this.commandBus.handle(createVehicleCommand);

        return result.map(vehicle -> ResponseEntity.created(URI.create("/v1/vehicle/" + vehicle.getId().value().getPlainValue()))
                .body(this.vehicleResourceMapper.mapToResource(vehicle))).orElseThrow(this::mapErrorToResponse);
    }

    private WrongParametersException mapErrorToResponse(final CreateVehicleCommandHandlerError createVehicleCommandHandlerError) {
        return new WrongParametersException(createVehicleCommandHandlerError.value());
    }

    @Override
    public ResponseEntity<VehicleResource> findVehicleById(final String vehicleId) {
        final var query = new FindVehicleByIdQuery(VehicleId.from(vehicleId));
        return this.queryBus.handle(query).map(this.vehicleResourceMapper::mapToResource).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.badRequest().build());
    }
}
