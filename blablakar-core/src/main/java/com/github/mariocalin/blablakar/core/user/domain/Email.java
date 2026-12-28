package com.github.mariocalin.blablakar.core.user.domain;

import java.util.Locale;
import org.apache.commons.validator.routines.EmailValidator;

public record Email(String value) {
  private static final EmailValidator emailValidator = EmailValidator.getInstance();

  public Email {
    if (!emailValidator.isValid(value)) {
      throw new IllegalArgumentException("Email is not valid");
    }

    value = value.toLowerCase(Locale.ROOT);
  }

  public static Email from(final String emailValue) {
    return new Email(emailValue);
  }
}
