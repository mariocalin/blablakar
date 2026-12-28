package com.github.mariocalin.blablakar.app.vehicle.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.web.BusinessErrorException;
import com.github.mariocalin.blablakar.app.shared.web.NotFoundException;
import com.github.mariocalin.blablakar.app.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommand;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleByIdAndOwnerIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.*;
import java.net.URI;
import java.util.Optional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VehicleController extends RestBaseController implements VehicleEndpoint {

  private final VehicleResourceMapper vehicleResourceMapper;

  protected VehicleController(
      final QueryBus queryBus,
      final CommandBus commandBus,
      final VehicleResourceMapper vehicleResourceMapper) {
    super(queryBus, commandBus);
    this.vehicleResourceMapper = vehicleResourceMapper;
  }

  @Override
  public ResponseEntity<VehicleResource> createVehicle(final CreateVehicleRequest request) {
    final var createVehicleCommand =
        new CreateVehicleCommand(
            currentUser(),
            VehicleModel.from(request.model()),
            VehicleSeats.from(request.seats()),
            LicensePlate.from(request.licensePlate()),
            Optional.ofNullable(request.registrationDate())
                .map(VehicleRegistrationDate::from)
                .orElse(null));

    final Result<Vehicle, CreateVehicleCommandHandlerError> result =
        this.commandBus.handle(createVehicleCommand);

    return switch (result) {
      case Result.Ok(final var vehicle) ->
          ResponseEntity.created(URI.create("/api/v1/vehicle/" + vehicle.id().value().toString()))
              .body(this.vehicleResourceMapper.mapToResource(vehicle));
      case Result.Err(final var error) -> throw mapErrorToResponse(error);
    };
  }

  private BusinessErrorException mapErrorToResponse(
      final CreateVehicleCommandHandlerError createVehicleCommandHandlerError) {
    return new BusinessErrorException(
        createVehicleCommandHandlerError, createVehicleCommandHandlerError.value());
  }

  @Override
  public ResponseEntity<VehicleResource> findVehicleById(final String vehicleId) {
    final var query = new FindVehicleByIdAndOwnerIdQuery(VehicleId.from(vehicleId), currentUser());
    return this.queryBus
        .handle(query)
        .map(this.vehicleResourceMapper::mapToResource)
        .map(ResponseEntity::ok)
        .orElseThrow(() -> new NotFoundException("The vehicle does not exist"));
  }
}
