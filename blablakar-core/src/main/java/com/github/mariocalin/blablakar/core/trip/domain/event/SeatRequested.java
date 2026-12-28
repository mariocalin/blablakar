package com.github.mariocalin.blablakar.core.trip.domain.event;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.DomainEvent;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;

/** A user requested a seat in the trip of the owner. */
public record SeatRequested(TripId tripId, UserId ownerId, UserId userId) implements DomainEvent {

  public SeatRequested {
    requireNonNull(tripId, "tripId must not be null");
    requireNonNull(ownerId, "ownerId must not be null");
    requireNonNull(userId, "userId must not be null");
  }
}
