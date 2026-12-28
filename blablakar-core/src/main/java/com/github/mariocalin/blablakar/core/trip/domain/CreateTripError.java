package com.github.mariocalin.blablakar.core.trip.domain;

public enum CreateTripError {
  DATE_IS_PAST("Date is past");

  private final String value;

  CreateTripError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
