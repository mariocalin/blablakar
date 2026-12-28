package com.github.mariocalin.blablakar.core.trip.application.command;

public enum CreateTripCommandHandlerError {
  OWNER_DOES_NOT_EXIST("Owner does not exists"),
  VEHICLE_NOT_OWNER("The user is not the owner of the vehicle"),
  DATE_IS_PAST("Date is past"),
  SEATS_EXCEED_VEHICLE("The trip cannot have more seats than the vehicle");

  private final String value;

  CreateTripCommandHandlerError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
