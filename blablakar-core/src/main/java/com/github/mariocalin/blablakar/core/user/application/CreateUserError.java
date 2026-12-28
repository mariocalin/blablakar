package com.github.mariocalin.blablakar.core.user.application;

public enum CreateUserError {
  USER_ALREADY_EXISTS("User already exists");

  private final String value;

  CreateUserError(final String value) {
    this.value = value;
  }

  public String value() {
    return value;
  }
}
