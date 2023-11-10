package com.github.mariocalin.blablakar.core.user.domain;

import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.lang.NonNull;

public record Email(@NonNull String value) {
    private static final EmailValidator emailValidator = EmailValidator.getInstance();

    public Email {
        if (!emailValidator.isValid(value)) {
            throw new IllegalArgumentException("Email is not valid");
        }
    }

    public static Email from(@NonNull final String emailValue) {
        return new Email(emailValue);
    }
}

