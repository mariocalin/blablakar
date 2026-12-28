package com.github.mariocalin.blablakar.core.vehicle.application;

public enum CreateVehicleError {
  LICENSE_PLATE_ALREADY_EXISTS("License plate already exists");

  private final String value;

  CreateVehicleError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
