package com.github.mariocalin.blablakar.core.shared.validation;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IdentifierValidator implements ConstraintValidator<ValidIdentifier, String> {

    @Override
    public void initialize(final ValidIdentifier constraintAnnotation) {
        // Implementation not needed
    }

    @Override
    public boolean isValid(final String value, final ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            return false;
        }

        try {
            Identifier.from(value);
        } catch (final IllegalArgumentException e) {
            return false;
        }

        return true;

    }
}