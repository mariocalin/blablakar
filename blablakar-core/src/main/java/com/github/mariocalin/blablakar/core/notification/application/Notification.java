package com.github.mariocalin.blablakar.core.notification.application;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.notification.domain.NotificationType;
import com.github.mariocalin.blablakar.core.trip.application.query.TripSummary;

/** What happened and to which trip. It has the data, not the text. */
public record Notification(NotificationType type, TripSummary trip) {

  public Notification {
    requireNonNull(type, "type must not be null");
    requireNonNull(trip, "trip must not be null");
  }
}
