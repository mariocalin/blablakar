package com.github.mariocalin.blablakar.core.trip.application.command;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;

public record RequestSeatCommand(@Traced TripId tripId, @Traced UserId userId)
    implements Command<TripSeatRequest, RequestSeatCommandHandlerError> {

  public RequestSeatCommand {
    requireNonNull(tripId, "tripId must not be null");
    requireNonNull(userId, "userId must not be null");
  }
}
