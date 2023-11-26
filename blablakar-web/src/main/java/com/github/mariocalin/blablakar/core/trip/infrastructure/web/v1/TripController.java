package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.shared.web.WrongParametersException;
import com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommand;
import com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommandHandlerError;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
public class TripController extends RestBaseController implements TripEndpoint {

    private final TripResourceMapper tripResourceMapper;

    protected TripController(final QueryBus queryBus, final CommandBus commandBus, final TripResourceMapper tripResourceMapper) {
        super(queryBus, commandBus);
        this.tripResourceMapper = tripResourceMapper;
    }

    @Override
    public ResponseEntity<TripResource> createTrip(final CreateTripRequest request) {
        final CreateTripCommand command = createCommandFromRequest(request);
        final CommandResult<Trip, CreateTripCommandHandlerError> result = this.commandBus.handle(command);
        return result.map(trip -> ResponseEntity.created(URI.create("/v1/trip/" + trip.getTripId().value().getPlainValue()))
                .body(this.tripResourceMapper.mapToResource(trip))).orElseThrow(this::mapErrorToResponse);
    }

    private WrongParametersException mapErrorToResponse(final CreateTripCommandHandlerError createTripCommandHandlerError) {
        return new WrongParametersException(createTripCommandHandlerError.value());
    }

    private CreateTripCommand createCommandFromRequest(final CreateTripRequest request) {
        return new CreateTripCommand(currentUser(), VehicleId.from(request.vehicleId()), TripDate.from(request.date()),
                getLocationFrom(request.origin()), getLocationFrom(request.destination()), TripName.from(request.name()));
    }

    private Location getLocationFrom(final LocationRequest request) {
        return new Location(request.latitude(), request.longitude());
    }
}
