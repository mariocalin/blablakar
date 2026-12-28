package com.github.mariocalin.blablakar.app.notification.out.email;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.github.mariocalin.blablakar.app.email.EmailMessage;
import com.github.mariocalin.blablakar.app.email.EmailOutbox;
import com.github.mariocalin.blablakar.core.notification.application.Notification;
import com.github.mariocalin.blablakar.core.notification.application.Recipient;
import com.github.mariocalin.blablakar.core.notification.domain.NotificationType;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary.Place;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class EmailNotificationChannelTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2029-12-01T10:00:00Z"), ZoneOffset.UTC);

  private final EmailOutbox outbox = mock(EmailOutbox.class);
  private final EmailNotificationChannel sut = new EmailNotificationChannel(outbox, CLOCK);

  @Test
  void the_email_says_what_happened_and_to_which_trip() {
    final var trip =
        new TripSummary(
            "Murcia - Madrid",
            OffsetDateTime.parse("2030-01-01T10:00:00Z"),
            new Place(38.0053, -1.1573),
            new Place(40.4194, -3.6926));

    sut.send(
        new Recipient("jane@mail.com"), new Notification(NotificationType.SEAT_REQUESTED, trip));

    verify(outbox)
        .add(
            new EmailMessage(
                "jane@mail.com",
                "A user has requested a seat in your trip",
                """
                Trip: Murcia - Madrid
                Date: 2030-01-01 10:00 UTC
                Origin: 38.0053, -1.1573
                Destination: 40.4194, -3.6926
                """),
            OffsetDateTime.now(CLOCK));
  }
}
