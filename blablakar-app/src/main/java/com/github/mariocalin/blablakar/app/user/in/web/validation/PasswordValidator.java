package com.github.mariocalin.blablakar.app.user.in.web.validation;

import com.github.mariocalin.blablakar.core.user.domain.PlainPassword;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class PasswordValidator implements ConstraintValidator<ValidPassword, String> {

  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      PlainPassword.from(value);
    } catch (final IllegalArgumentException e) {
      return false;
    }

    return true;
  }
}
