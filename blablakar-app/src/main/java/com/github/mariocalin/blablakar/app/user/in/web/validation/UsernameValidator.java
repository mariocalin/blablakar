package com.github.mariocalin.blablakar.app.user.in.web.validation;

import com.github.mariocalin.blablakar.core.user.domain.Username;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class UsernameValidator implements ConstraintValidator<ValidUsername, String> {

  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      Username.from(value);
    } catch (final IllegalArgumentException e) {
      return false;
    }

    return true;
  }
}
