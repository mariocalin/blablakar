package com.github.mariocalin.blablakar.core.shared.domain;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {

  public UserId {
    Objects.requireNonNull(value, "value must not be null");
  }

  public static UserId generate() {
    return new UserId(UUID.randomUUID());
  }

  public static UserId from(final String value) {
    return new UserId(UUID.fromString(value));
  }
}
