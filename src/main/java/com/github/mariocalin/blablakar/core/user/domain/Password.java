package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

public class Password extends ValueObject<String> {

    private Password(final String value) {
        super(value);
    }

    public static Password from(@NonNull final String value) {
        Strings.requireNotBlank(value);

        return new Password(value);
    }
}
