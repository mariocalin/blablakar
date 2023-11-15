package com.github.mariocalin.blablakar.core.trip.application.command;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.DateProvider;
import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserByIdQuery;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleByIdAndOwnerIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import org.springframework.stereotype.Component;

import static com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommandHandlerError.*;

@Component
public class CreateTripCommandHandler implements CommandHandler<CreateTripCommand, Trip, CreateTripCommandHandlerError> {
    private final QueryBus queryBus;
    private final TripRepository tripRepository;
    private final DateProvider dateProvider;

    public CreateTripCommandHandler(final QueryBus queryBus, final TripRepository tripRepository, final DateProvider dateProvider) {
        this.queryBus = queryBus;
        this.tripRepository = tripRepository;
        this.dateProvider = dateProvider;
    }

    @Override
    public CommandResult<Trip, CreateTripCommandHandlerError> handle(final CreateTripCommand command) {
        // Ensure owner exists
        if (doesOwnerExist(command.ownerId())) {
            return CommandResult.error(OWNER_DOES_NOT_EXIST);
        }

        //
        if (vehicleIsNotOwnByOwner(command.vehicleId(), command.ownerId())) {
            return CommandResult.error(VEHICLE_NOT_OWNER);
        }

        if (isTripDatePast(command.tripDate())) {
            return CommandResult.error(DATE_IS_PAST);
        }

        final Trip trip =
                new Trip(new TripId(Identifier.provide()), command.ownerId(), command.vehicleId(), command.tripName(), command.tripDate(),
                        command.origin(), command.destination());

        this.tripRepository.create(trip);

        return CommandResult.ok(trip);
    }
    
    private boolean isTripDatePast(final TripDate tripDate) {
        return tripDate.value().isBefore(this.dateProvider.timeNow());
    }

    private boolean vehicleIsNotOwnByOwner(final VehicleId vehicleId, final UserId ownerId) {
        return this.queryBus.handle(new FindVehicleByIdAndOwnerIdQuery(vehicleId, ownerId)).isEmpty();
    }

    private boolean doesOwnerExist(final UserId ownerId) {
        return this.queryBus.handle(new FindUserByIdQuery(ownerId)).isEmpty();
    }
}
