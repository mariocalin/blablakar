package com.github.mariocalin.blablakar.app.vehicle.in.web.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class VehicleSeatsValidator implements ConstraintValidator<ValidVehicleSeats, Integer> {
  @Override
  public boolean isValid(final @Nullable Integer value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      VehicleSeats.from(value);
    } catch (final Exception ex) {
      return false;
    }

    return true;
  }
}
