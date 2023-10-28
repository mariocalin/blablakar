package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import java.net.URI;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommand;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleByIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class VehicleController extends RestBaseController implements VehicleEndpoint {

  private final VehicleResourceMapper vehicleResourceMapper;

  protected VehicleController(final QueryBus queryBus, final CommandBus commandBus, final VehicleResourceMapper vehicleResourceMapper) {
    super(queryBus, commandBus);
    this.vehicleResourceMapper = vehicleResourceMapper;
  }

  @Override
  public ResponseEntity<VehicleResource> createVehicle(final CreateVehicleRequest request) {
    final var createVehicleCommand = new CreateVehicleCommand(UserId.from(currentUser().getUserId()), VehicleModel.from(request.model()),
        VehicleSeats.from(request.seats()), VehicleRegistrationDate.from(request.registrationDate()),
        LicensePlate.from(request.licensePlate()));

    final CommandResult<Vehicle, CreateVehicleCommandHandlerError> result = this.commandBus.handle(createVehicleCommand);

    final var vehicle = result.getSuccessValue();

    return ResponseEntity.created(URI.create("/v1/vehicle/" + vehicle.getId().value))
        .body(this.vehicleResourceMapper.mapToResource(vehicle));
  }

  @Override
  public ResponseEntity<VehicleResource> findVehicleById(final String vehicleId) {
    final var query = new FindVehicleByIdQuery(VehicleId.from(vehicleId));
    return this.queryBus.handle(query).map(this.vehicleResourceMapper::mapToResource).map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.badRequest().build());
  }
}
