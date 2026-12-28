package com.github.mariocalin.blablakar.app.vehicle.in.web.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleRegistrationDate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public class VehicleRegistrationDateValidator
    implements ConstraintValidator<ValidVehicleRegistrationDate, LocalDate> {

  @Override
  public boolean isValid(
      final @Nullable LocalDate value, final ConstraintValidatorContext context) {
    if (value == null) {
      return true;
    }

    try {
      VehicleRegistrationDate.from(value);
    } catch (final Exception ex) {
      return false;
    }

    return true;
  }
}
