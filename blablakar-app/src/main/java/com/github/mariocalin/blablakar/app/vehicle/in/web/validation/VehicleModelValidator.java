package com.github.mariocalin.blablakar.app.vehicle.in.web.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.jspecify.annotations.Nullable;

public class VehicleModelValidator implements ConstraintValidator<ValidVehicleModel, String> {

  @Override
  public boolean isValid(final @Nullable String value, final ConstraintValidatorContext context) {
    if (value == null) {
      return false;
    }

    try {
      VehicleModel.from(value);
    } catch (final Exception ex) {
      return false;
    }

    return true;
  }
}
