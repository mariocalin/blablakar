package com.github.mariocalin.blablakar.core.shared.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.UUID;

public class ValidUUIDValidator implements ConstraintValidator<ValidUUID, String> {

  @Override
  public void initialize(final ValidUUID constraintAnnotation) {
  }

  @Override
  public boolean isValid(final String value, final ConstraintValidatorContext context) {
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