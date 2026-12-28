package com.github.mariocalin.blablakar.core.notification.application.command;

public enum SendNotificationCommandHandlerError {
  RECIPIENT_DOES_NOT_EXIST("The recipient does not exist"),
  TRIP_DOES_NOT_EXIST("The trip does not exist");

  private final String value;

  SendNotificationCommandHandlerError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
