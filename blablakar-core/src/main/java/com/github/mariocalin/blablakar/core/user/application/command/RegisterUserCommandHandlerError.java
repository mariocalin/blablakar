package com.github.mariocalin.blablakar.core.user.application.command;

public enum RegisterUserCommandHandlerError {
  USER_ALREADY_EXISTS("User already exists");

  private final String value;

  RegisterUserCommandHandlerError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
