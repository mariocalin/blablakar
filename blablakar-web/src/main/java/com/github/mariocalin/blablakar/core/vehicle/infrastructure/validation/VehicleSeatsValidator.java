package com.github.mariocalin.blablakar.core.vehicle.infrastructure.validation;

import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class VehicleSeatsValidator implements ConstraintValidator<ValidVehicleSeats, Integer> {
    @Override
    public boolean isValid(final Integer value, final ConstraintValidatorContext context) {
        try {
            VehicleSeats.from(value);
        } catch (final Exception ex) {
            return false;
        }

        return true;
    }
}
