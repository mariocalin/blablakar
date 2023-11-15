package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import jakarta.validation.constraints.NotNull;

import java.util.LinkedHashSet;
import java.util.Set;

import static java.util.Objects.requireNonNull;

public class Trip {

    private final TripId tripId;

    private final UserId ownerId;

    private final VehicleId vehicleId;

    private final TripName name;

    private final TripDate date;

    private final Location origin;

    private final Location destination;

    private final Set<UserId> travellers;

    public Trip(@NotNull final TripId tripId, @NotNull final UserId ownerId, @NotNull final VehicleId vehicleId,
                @NotNull final TripName name, @NotNull final TripDate tripDate, @NotNull final Location origin,
                @NotNull final Location destination, @NotNull final Set<UserId> travellers) {
        this.tripId = requireNonNull(tripId, "tripId no debe ser nulo");
        this.ownerId = requireNonNull(ownerId, "ownerId no debe ser nulo");
        this.vehicleId = requireNonNull(vehicleId, "vehicleId no debe ser nulo");
        this.name = requireNonNull(name, "name no debe ser nulo");
        this.date = requireNonNull(tripDate, "date no debe ser nulo");
        this.origin = requireNonNull(origin, "origin no debe ser nulo");
        this.destination = requireNonNull(destination, "destination no debe ser nulo");
        this.travellers = requireNonNull(travellers, "travellers no debe ser nulo");
    }

    public Trip(@NotNull final TripId tripId, @NotNull final UserId ownerId, @NotNull final VehicleId vehicleId,
                @NotNull final TripName name, @NotNull final TripDate tripDate, @NotNull final Location origin,
                @NotNull final Location destination) {
        this(tripId, ownerId, vehicleId, name, tripDate, origin, destination, new LinkedHashSet<>());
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

    public Set<UserId> getTravellers() {
        return Set.copyOf(travellers);
    }
}
