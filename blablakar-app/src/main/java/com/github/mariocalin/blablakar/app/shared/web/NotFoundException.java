package com.github.mariocalin.blablakar.app.shared.web;

/** The item of the path does not exist, or the user cannot see it. */
public class NotFoundException extends RuntimeException {

  public NotFoundException(final String reason) {
    super(reason);
  }
}
