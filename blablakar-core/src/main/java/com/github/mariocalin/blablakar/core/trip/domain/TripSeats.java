package com.github.mariocalin.blablakar.core.trip.domain;

import static com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus.REJECTED;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public record TripSeats(Integer maxSeats, Set<TripSeatRequest> requests) {

  public TripSeats {
    Objects.requireNonNull(maxSeats);
    Objects.requireNonNull(requests);

    if (maxSeats < 1) {
      throw new IllegalArgumentException("A trip must have at least one seat");
    }

    requests = Set.copyOf(requests);
  }

  static TripSeats fromAvailableSeats(final int availableSeats) {
    return new TripSeats(availableSeats, Set.of());
  }

  Integer availableSeats() {
    return Math.toIntExact(maxSeats - this.requests.stream().filter(TripSeats::takesASeat).count());
  }

  private static boolean takesASeat(final TripSeatRequest request) {
    return !request.status().equals(REJECTED);
  }

  TripSeats addSeat(final TripSeatRequest tripSeatRequest) {
    final var newRequests = new HashSet<>(requests);
    newRequests.add(tripSeatRequest);
    return new TripSeats(maxSeats, newRequests);
  }
}
