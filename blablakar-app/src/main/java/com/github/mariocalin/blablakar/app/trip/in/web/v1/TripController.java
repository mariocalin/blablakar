package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.web.BusinessErrorException;
import com.github.mariocalin.blablakar.app.shared.web.NotFoundException;
import com.github.mariocalin.blablakar.app.shared.web.RestBaseController;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommand;
import com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommandHandlerError;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommand;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommandHandlerError;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TripController extends RestBaseController implements TripEndpoint {

  private final TripResourceMapper tripResourceMapper;

  protected TripController(
      final QueryBus queryBus,
      final CommandBus commandBus,
      final TripResourceMapper tripResourceMapper) {
    super(queryBus, commandBus);
    this.tripResourceMapper = tripResourceMapper;
  }

  @Override
  public ResponseEntity<TripResource> createTrip(final CreateTripRequest request) {
    final CreateTripCommand command = createCommandFromRequest(request);
    final Result<Trip, CreateTripCommandHandlerError> result = this.commandBus.handle(command);
    return switch (result) {
      case Result.Ok(final var trip) ->
          ResponseEntity.created(URI.create("/api/v1/trip/" + trip.tripId().value().toString()))
              .body(this.tripResourceMapper.mapToResource(trip));
      case Result.Err(final var error) -> throw mapErrorToResponse(error);
    };
  }

  @Override
  public ResponseEntity<SeatRequestResource> requestSeat(final String tripId) {
    final var command = new RequestSeatCommand(TripId.from(tripId), currentUser());
    final Result<TripSeatRequest, RequestSeatCommandHandlerError> result =
        this.commandBus.handle(command);
    return switch (result) {
      case Result.Ok(final var request) ->
          ResponseEntity.status(HttpStatus.CREATED)
              .body(
                  new SeatRequestResource(tripId, request.requestDate(), request.status().name()));
      case Result.Err(final var error) -> throw mapErrorToResponse(error);
    };
  }

  private BusinessErrorException mapErrorToResponse(
      final CreateTripCommandHandlerError createTripCommandHandlerError) {
    return new BusinessErrorException(
        createTripCommandHandlerError, createTripCommandHandlerError.value());
  }

  private RuntimeException mapErrorToResponse(final RequestSeatCommandHandlerError error) {
    if (error == RequestSeatCommandHandlerError.TRIP_DOES_NOT_EXIST) {
      return new NotFoundException(error.value());
    }
    return new BusinessErrorException(error, error.value());
  }

  private CreateTripCommand createCommandFromRequest(final CreateTripRequest request) {
    return new CreateTripCommand(
        currentUser(),
        VehicleId.from(request.vehicleId()),
        TripDate.from(request.date()),
        getLocationFrom(request.origin()),
        getLocationFrom(request.destination()),
        TripName.from(request.name()),
        request.seats());
  }

  private Location getLocationFrom(final LocationRequest request) {
    return new Location(request.latitude(), request.longitude());
  }
}
