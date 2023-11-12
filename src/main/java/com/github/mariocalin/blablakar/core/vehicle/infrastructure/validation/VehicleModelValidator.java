package com.github.mariocalin.blablakar.core.vehicle.infrastructure.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VehicleModelValidator implements ConstraintValidator<ValidVehicleModel, String> {

    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        try {
            VehicleModel.from(value);
        } catch (final IllegalArgumentException ex) {
            return false;
        }

        return true;
    }
}
