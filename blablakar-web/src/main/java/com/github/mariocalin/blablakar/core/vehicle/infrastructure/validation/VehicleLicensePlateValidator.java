package com.github.mariocalin.blablakar.core.vehicle.infrastructure.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlate;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VehicleLicensePlateValidator implements ConstraintValidator<ValidVehicleLicensePLate, String> {
    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        try {
            LicensePlate.from(value);
        } catch (final Exception ex) {
            return false;
        }

        return true;
    }
}
