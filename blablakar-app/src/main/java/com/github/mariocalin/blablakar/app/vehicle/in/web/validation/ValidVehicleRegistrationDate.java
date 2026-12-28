package com.github.mariocalin.blablakar.app.vehicle.in.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A missing value is valid: use {@code @NotNull} too if the field is required. */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = VehicleRegistrationDateValidator.class)
public @interface ValidVehicleRegistrationDate {

  String message() default "The year must be between 1900 and 9999";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
