package com.github.mariocalin.blablakar.core.notification.application.command;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.notification.application.Notification;
import com.github.mariocalin.blablakar.core.notification.domain.NotificationType;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;

public record SendNotificationCommand(
    @Traced UserId recipientId, @Traced NotificationType type, @Traced TripId tripId)
    implements Command<Notification, SendNotificationCommandHandlerError> {

  public SendNotificationCommand {
    requireNonNull(recipientId, "recipientId must not be null");
    requireNonNull(type, "type must not be null");
    requireNonNull(tripId, "tripId must not be null");
  }
}
