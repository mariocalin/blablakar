package com.github.mariocalin.blablakar.app.trip.in.web.validation;

import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class TripNameValidator implements ConstraintValidator<ValidTripName, String> {

  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      TripName.from(value);
    } catch (final IllegalArgumentException e) {
      return false;
    }

    return true;
  }
}
