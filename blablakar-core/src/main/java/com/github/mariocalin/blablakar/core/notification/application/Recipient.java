package com.github.mariocalin.blablakar.core.notification.application;

import static java.util.Objects.requireNonNull;

/** How to reach the user who gets a notification. */
public record Recipient(String email) {

  public Recipient {
    requireNonNull(email, "email must not be null");
  }
}
