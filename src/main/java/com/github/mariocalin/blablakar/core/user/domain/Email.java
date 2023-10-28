package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.apache.commons.validator.routines.EmailValidator;
import org.springframework.lang.NonNull;

public class Email extends ValueObject<String> {

    private static final EmailValidator emailValidator = EmailValidator.getInstance();

    private Email(final String value) {
        super(value);
    }

    public static Email from(@NonNull final String emailValue) {
        if (!emailValidator.isValid(emailValue)) {
            throw new IllegalArgumentException("Email is not valid");
        }

        return new Email(emailValue);
    }
}
