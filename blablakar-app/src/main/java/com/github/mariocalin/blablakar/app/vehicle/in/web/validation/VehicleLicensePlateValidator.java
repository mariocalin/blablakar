package com.github.mariocalin.blablakar.app.vehicle.in.web.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class VehicleLicensePlateValidator
    implements ConstraintValidator<ValidVehicleLicensePLate, String> {
  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      LicensePlate.from(value);
    } catch (final Exception ex) {
      return false;
    }

    return true;
  }
}
