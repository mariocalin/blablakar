package com.github.mariocalin.blablakar.core.notification.application.command;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.notification.application.Notification;
import com.github.mariocalin.blablakar.core.notification.application.NotificationChannel;
import com.github.mariocalin.blablakar.core.notification.application.Recipient;
import com.github.mariocalin.blablakar.core.trip.application.query.FindTripSummaryByIdQuery;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserEmailByIdQuery;
import java.util.Optional;

public class SendNotificationCommandHandler
    implements CommandHandler<
        SendNotificationCommand, Notification, SendNotificationCommandHandlerError> {
  private final QueryBus queryBus;
  private final NotificationChannel channel;

  public SendNotificationCommandHandler(
      final QueryBus queryBus, final NotificationChannel channel) {
    this.queryBus = queryBus;
    this.channel = channel;
  }

  @Override
  public Result<Outcome<Notification>, SendNotificationCommandHandlerError> handle(
      final SendNotificationCommand command) {
    final Optional<String> email =
        this.queryBus.handle(new FindUserEmailByIdQuery(command.recipientId()));
    if (email.isEmpty()) {
      return Result.error(SendNotificationCommandHandlerError.RECIPIENT_DOES_NOT_EXIST);
    }

    final Optional<TripSummary> trip =
        this.queryBus.handle(new FindTripSummaryByIdQuery(command.tripId()));
    if (trip.isEmpty()) {
      return Result.error(SendNotificationCommandHandlerError.TRIP_DOES_NOT_EXIST);
    }

    final var notification = new Notification(command.type(), trip.get());
    this.channel.send(new Recipient(email.get()), notification);

    return Result.ok(Outcome.of(notification));
  }
}
