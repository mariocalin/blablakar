package com.github.mariocalin.blablakar.app.trip.in.web.validation;

import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

public class TripDateValidator implements ConstraintValidator<ValidTripDate, OffsetDateTime> {

  @Override
  public boolean isValid(
      final @Nullable OffsetDateTime value, final ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }

    try {
      TripDate.from(value);
    } catch (final Exception ex) {
      return false;
    }

    return true;
  }
}
