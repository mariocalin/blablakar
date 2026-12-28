package com.github.mariocalin.blablakar.app.trip.in.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = TripNameValidator.class)
public @interface ValidTripName {

  String message() default "must have from 1 to 200 characters, and not only spaces";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
