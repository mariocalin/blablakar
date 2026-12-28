package com.github.mariocalin.blablakar.core.notification.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.notification.application.Notification;
import com.github.mariocalin.blablakar.core.notification.application.NotificationChannel;
import com.github.mariocalin.blablakar.core.notification.application.Recipient;
import com.github.mariocalin.blablakar.core.notification.domain.NotificationType;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.query.FindTripSummaryByIdQuery;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary.Place;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.user.application.query.FindUserEmailByIdQuery;
import com.github.mariocalin.blablakar.utils.ResultAssert;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SendNotificationCommandHandlerTest {
  private static final TripSummary TRIP =
      new TripSummary(
          "Murcia - Madrid",
          OffsetDateTime.parse("2030-01-01T10:00:00Z"),
          new Place(38.0053, -1.1573),
          new Place(40.4194, -3.6926));

  private final SendNotificationCommand command =
      new SendNotificationCommand(
          UserId.generate(), NotificationType.SEAT_REQUESTED, TripId.generate());
  private final QueryBus queryBus = mock(QueryBus.class);
  private final NotificationChannel channel = mock(NotificationChannel.class);
  private final SendNotificationCommandHandler sut =
      new SendNotificationCommandHandler(queryBus, channel);

  @Test
  void the_recipient_gets_what_happened_and_to_which_trip() {
    givenTheEmailOfTheRecipientIs(Optional.of("jane@mail.com"));
    givenTheTripIs(Optional.of(TRIP));

    final var result = sut.handle(command);

    final var notification = new Notification(NotificationType.SEAT_REQUESTED, TRIP);
    assertThat(ResultAssert.assertThat(result).isOk().value()).isEqualTo(notification);
    verify(channel).send(new Recipient("jane@mail.com"), notification);
  }

  @Test
  void the_recipient_must_exist() {
    givenTheEmailOfTheRecipientIs(Optional.empty());
    givenTheTripIs(Optional.of(TRIP));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result)
        .isError(SendNotificationCommandHandlerError.RECIPIENT_DOES_NOT_EXIST);
    verifyNoInteractions(channel);
  }

  @Test
  void the_trip_must_exist() {
    givenTheEmailOfTheRecipientIs(Optional.of("jane@mail.com"));
    givenTheTripIs(Optional.empty());

    final var result = sut.handle(command);

    ResultAssert.assertThat(result)
        .isError(SendNotificationCommandHandlerError.TRIP_DOES_NOT_EXIST);
    verifyNoInteractions(channel);
  }

  private void givenTheEmailOfTheRecipientIs(final Optional<String> email) {
    when(queryBus.handle(new FindUserEmailByIdQuery(command.recipientId()))).thenReturn(email);
  }

  private void givenTheTripIs(final Optional<TripSummary> trip) {
    when(queryBus.handle(new FindTripSummaryByIdQuery(command.tripId()))).thenReturn(trip);
  }
}
