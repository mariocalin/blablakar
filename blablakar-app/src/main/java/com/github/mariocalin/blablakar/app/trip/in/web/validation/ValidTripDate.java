package com.github.mariocalin.blablakar.app.trip.in.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A missing value is valid: use {@code @NotNull} too if the field is required. */
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TripDateValidator.class)
public @interface ValidTripDate {

  String message() default "The year must not be after 9999";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
