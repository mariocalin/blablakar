package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;

/** A password after it is hashed, the only form in which a user keeps it. */
public record HashedPassword(String value) {
  public HashedPassword {
    Strings.requireNotBlank(value);
  }

  public static HashedPassword from(final String value) {
    return new HashedPassword(value);
  }
}
