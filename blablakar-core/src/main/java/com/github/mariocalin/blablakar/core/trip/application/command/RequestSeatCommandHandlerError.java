package com.github.mariocalin.blablakar.core.trip.application.command;

public enum RequestSeatCommandHandlerError {
  USER_DOES_NOT_EXIST("The user does not exist"),
  TRIP_DOES_NOT_EXIST("The trip does not exist"),
  OWNER_CANNOT_REQUEST("The owner cannot request a seat in his or her own trip"),
  TRIP_NOT_PENDING("The trip is not pending"),
  DATE_IS_PAST("The date of the trip has passed"),
  USER_ALREADY_REQUESTED("The user has already requested a seat"),
  NO_SEATS_AVAILABLE("The trip has no available seats");

  private final String value;

  RequestSeatCommandHandlerError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
