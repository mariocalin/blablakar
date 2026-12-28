package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import java.nio.charset.StandardCharsets;

/** A password as the user types it. Hash it with {@code PasswordEncoder} before you keep it. */
public record PlainPassword(String value) {
  private static final int MIN_CHARACTERS = 6;

  /** The limit of BCrypt, which hashes the passwords. */
  private static final int MAX_BYTES = 72;

  public PlainPassword {
    Strings.requireNotBlank(value);
    if (value.length() < MIN_CHARACTERS) {
      throw new IllegalArgumentException(
          "Password must have at least " + MIN_CHARACTERS + " characters");
    }
    if (value.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
      throw new IllegalArgumentException("Password must have at most " + MAX_BYTES + " bytes");
    }
  }

  public static PlainPassword from(final String value) {
    return new PlainPassword(value);
  }

  /** Hides the value, so that the password does not end in a log. */
  @Override
  public String toString() {
    return "PlainPassword[value=***]";
  }
}
