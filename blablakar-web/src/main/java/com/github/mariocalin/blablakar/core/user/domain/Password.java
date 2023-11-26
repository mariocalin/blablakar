package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import org.springframework.lang.NonNull;

public record Password(@NonNull String value) {
    public Password {
        Strings.requireNotBlank(value);
    }

    public static Password from(@NonNull final String value) {
        return new Password(value);
    }
}

