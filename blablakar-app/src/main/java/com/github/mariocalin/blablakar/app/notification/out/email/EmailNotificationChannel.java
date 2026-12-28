package com.github.mariocalin.blablakar.app.notification.out.email;

import com.github.mariocalin.blablakar.app.email.EmailMessage;
import com.github.mariocalin.blablakar.app.email.EmailOutbox;
import com.github.mariocalin.blablakar.core.notification.application.Notification;
import com.github.mariocalin.blablakar.core.notification.application.NotificationChannel;
import com.github.mariocalin.blablakar.core.notification.application.Recipient;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary.Place;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import org.springframework.stereotype.Component;

/** Writes the text of each notification as an email, and leaves it in the outbox. */
@Component
class EmailNotificationChannel implements NotificationChannel {

  private static final DateTimeFormatter DATE_FORMAT =
      DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'", Locale.ROOT);

  private final EmailOutbox outbox;
  private final Clock clock;

  EmailNotificationChannel(final EmailOutbox outbox, final Clock clock) {
    this.outbox = outbox;
    this.clock = clock;
  }

  @Override
  public void send(final Recipient recipient, final Notification notification) {
    final String subject =
        switch (notification.type()) {
          case SEAT_REQUESTED -> "A user has requested a seat in your trip";
        };

    outbox.add(
        new EmailMessage(recipient.email(), subject, describe(notification.trip())),
        OffsetDateTime.now(clock));
  }

  private static String describe(final TripSummary trip) {
    return """
    Trip: %s
    Date: %s
    Origin: %s
    Destination: %s
    """
        .formatted(
            trip.name(),
            DATE_FORMAT.format(trip.date()),
            describe(trip.origin()),
            describe(trip.destination()));
  }

  private static String describe(final Place place) {
    return place.latitude() + ", " + place.longitude();
  }
}
