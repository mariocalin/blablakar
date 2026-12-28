package com.github.mariocalin.blablakar.app.user.in.web.validation;

import com.github.mariocalin.blablakar.core.user.domain.Email;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class EmailValidator implements ConstraintValidator<ValidEmail, String> {

  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      Email.from(value);
    } catch (final IllegalArgumentException e) {
      return false;
    }

    return true;
  }
}
