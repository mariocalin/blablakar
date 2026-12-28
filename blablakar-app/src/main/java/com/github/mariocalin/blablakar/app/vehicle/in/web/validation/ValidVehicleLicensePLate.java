package com.github.mariocalin.blablakar.app.vehicle.in.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = VehicleLicensePlateValidator.class)
public @interface ValidVehicleLicensePLate {
  String message() default "Invalid Vehicle License Plate";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
