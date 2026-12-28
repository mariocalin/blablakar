package com.github.mariocalin.blablakar.core.trip.domain;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.time.OffsetDateTime;
import java.util.Optional;

public record Trip(
    @Traced TripId tripId,
    UserId ownerId,
    VehicleId vehicleId,
    TripName name,
    TripDate date,
    Location origin,
    Location destination,
    TripSeats tripSeats,
    TripStatus status) {

  public Trip {
    requireNonNull(tripId, "tripId must not be null");
    requireNonNull(ownerId, "ownerId must not be null");
    requireNonNull(vehicleId, "vehicleId must not be null");
    requireNonNull(name, "name must not be null");
    requireNonNull(date, "date must not be null");
    requireNonNull(origin, "origin must not be null");
    requireNonNull(destination, "destination must not be null");
    requireNonNull(tripSeats, "tripSeats must not be null");
    requireNonNull(status, "status must not be null");
  }

  /**
   * Creates a new pending trip with all its seats free. The date of a new trip must be after {@code now},
   * but the constructor accepts past dates for the trips that already took place.
   */
  public static Result<Trip, CreateTripError> create(
      final TripId tripId,
      final UserId ownerId,
      final VehicleId vehicleId,
      final TripName name,
      final TripDate date,
      final Location origin,
      final Location destination,
      final int seats,
      final OffsetDateTime now) {
    if (isNotInTheFuture(date, now)) {
      return Result.error(CreateTripError.DATE_IS_PAST);
    }

    return Result.ok(
        new Trip(
            tripId,
            ownerId,
            vehicleId,
            name,
            date,
            origin,
            destination,
            TripSeats.fromAvailableSeats(seats),
            TripStatus.PENDING));
  }

  private static boolean isNotInTheFuture(final TripDate date, final OffsetDateTime now) {
    return !date.isAfter(now);
  }

  public Integer availableSeats() {
    return tripSeats().availableSeats();
  }

  public Result<Trip, RequestSeatError> requestForASeat(
      final UserId userRequestingSeat, final OffsetDateTime requestDate) {
    final var request =
        new TripSeatRequest(
            userRequestingSeat, requestDate, TripSeatRequest.TripSeatRequestStatus.REQUESTED);

    if (isTheOwner(userRequestingSeat)) {
      return Result.error(RequestSeatError.OWNER_CANNOT_REQUEST);
    }

    if (status != TripStatus.PENDING) {
      return Result.error(RequestSeatError.TRIP_NOT_PENDING);
    }

    if (isNotInTheFuture(date, requestDate)) {
      return Result.error(RequestSeatError.DATE_IS_PAST);
    }

    if (seatRequestOf(userRequestingSeat).isPresent()) {
      return Result.error(RequestSeatError.USER_ALREADY_REQUESTED);
    }

    if (availableSeats() <= 0) {
      return Result.error(RequestSeatError.NO_SEATS_AVAILABLE);
    }

    final var trip =
        new Trip(
            tripId,
            ownerId,
            vehicleId,
            name,
            date,
            origin,
            destination,
            tripSeats.addSeat(request),
            status);

    return Result.ok(trip);
  }

  public Optional<TripSeatRequest> seatRequestOf(final UserId user) {
    return tripSeats.requests().stream()
        .filter(request -> request.userId().equals(user))
        .findFirst();
  }

  private boolean isTheOwner(final UserId user) {
    return ownerId.equals(user);
  }
}
