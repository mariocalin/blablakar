package com.github.mariocalin.blablakar.core.trip.domain;

public enum RequestSeatError {
  OWNER_CANNOT_REQUEST("The owner cannot request a seat in his or her own trip"),
  TRIP_NOT_PENDING("The trip is not pending"),
  DATE_IS_PAST("The date of the trip has passed"),
  USER_ALREADY_REQUESTED("The user has already requested a seat"),
  NO_SEATS_AVAILABLE("The trip has no available seats");

  private final String value;

  RequestSeatError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
