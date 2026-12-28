package com.github.mariocalin.blablakar.core.notification.application.event;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.EventHandler;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.notification.application.command.SendNotificationCommand;
import com.github.mariocalin.blablakar.core.notification.domain.NotificationType;
import com.github.mariocalin.blablakar.core.trip.domain.event.SeatRequested;

public class NotifyOwnerOfSeatRequestEventHandler implements EventHandler<SeatRequested> {

  private final CommandBus commandBus;

  public NotifyOwnerOfSeatRequestEventHandler(final CommandBus commandBus) {
    this.commandBus = commandBus;
  }

  @Override
  public void handle(final SeatRequested event) {
    final var result =
        this.commandBus.handle(
            new SendNotificationCommand(
                event.ownerId(), NotificationType.SEAT_REQUESTED, event.tripId()));

    // Nobody waits for the answer of an event, so the exception is the way to get the error logged
    if (result instanceof Result.Err(final var error)) {
      throw new IllegalStateException("The owner was not notified: " + error.value());
    }
  }
}
