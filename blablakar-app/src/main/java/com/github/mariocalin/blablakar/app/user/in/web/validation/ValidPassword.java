package com.github.mariocalin.blablakar.app.user.in.web.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordValidator.class)
public @interface ValidPassword {

  String message() default "must have from 6 characters to 72 bytes, and not only spaces";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
