package com.github.mariocalin.blablakar.app.shared.web;

/**
 * A business rule is not met. The type is the name of a value of the error enum of the command, so
 * that the clients can tell the errors apart.
 */
public class BusinessErrorException extends RuntimeException {

  private final String type;

  public BusinessErrorException(final Enum<?> error, final String reason) {
    super(reason);
    this.type = error.name();
  }

  public String type() {
    return type;
  }
}
