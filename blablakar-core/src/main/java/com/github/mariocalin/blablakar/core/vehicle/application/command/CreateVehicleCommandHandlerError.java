package com.github.mariocalin.blablakar.core.vehicle.application.command;

public enum CreateVehicleCommandHandlerError {
  LICENSE_PLATE_ALREADY_EXISTS("License plate already exists"),
  OWNER_DOES_NOT_EXIST("Owner does not exists"),
  REGISTRATION_DATE_IS_FUTURE("The registration date cannot be after the current date");

  private final String value;

  CreateVehicleCommandHandlerError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
