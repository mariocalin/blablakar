package com.github.mariocalin.blablakar.app.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public class IdentifierValidator implements ConstraintValidator<ValidIdentifier, String> {

  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null || value.isEmpty()) {
      return false;
    }

    try {
      UUID.fromString(value);
    } catch (final IllegalArgumentException e) {
      return false;
    }

    return true;
  }
}
