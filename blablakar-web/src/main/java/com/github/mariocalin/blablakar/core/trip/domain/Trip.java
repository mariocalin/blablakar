package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import jakarta.validation.constraints.NotNull;
import org.springframework.lang.NonNull;

import java.time.LocalDateTime;

import static java.util.Objects.requireNonNull;

public class Trip {

    private final TripId tripId;

    private final UserId ownerId;

    private final VehicleId vehicleId;

    private final TripName name;

    private final TripDate date;

    private final Location origin;

    private final Location destination;

    private final TripSeats tripSeats;

    public Trip(@NotNull final TripId tripId, @NotNull final UserId ownerId, @NotNull final VehicleId vehicleId,
                @NotNull final TripName name, @NotNull final TripDate tripDate, @NotNull final Location origin,
                @NotNull final Location destination, @NonNull final TripSeats tripSeats) {
        this.tripId = requireNonNull(tripId, "tripId no debe ser nulo");
        this.ownerId = requireNonNull(ownerId, "ownerId no debe ser nulo");
        this.vehicleId = requireNonNull(vehicleId, "vehicleId no debe ser nulo");
        this.name = requireNonNull(name, "name no debe ser nulo");
        this.date = requireNonNull(tripDate, "date no debe ser nulo");
        this.origin = requireNonNull(origin, "origin no debe ser nulo");
        this.destination = requireNonNull(destination, "destination no debe ser nulo");
        this.tripSeats = requireNonNull(tripSeats, "tripSeats must not be null");
    }

    public TripId getTripId() {
        return tripId;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public VehicleId getVehicleId() {
        return vehicleId;
    }

    public TripName getName() {
        return name;
    }

    public TripDate getDate() {
        return date;
    }

    public Location getOrigin() {
        return origin;
    }

    public Location getDestination() {
        return destination;
    }

    public Integer getCountAvailableSeats() {
        return this.tripSeats.getCountAvailableSeats();
    }

    public void requestForASeat(final UserId userRequestingSeat, final LocalDateTime requestDate) {
        this.tripSeats.requestForASeat(userRequestingSeat, requestDate);
    }
}
