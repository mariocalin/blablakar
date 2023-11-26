package com.github.mariocalin.blablakar.core.user.domain;

import org.apache.commons.lang3.Range;
import org.springframework.lang.NonNull;

import java.util.Objects;

public record Username(@NonNull String value) {
    private static final Range<Integer> charactersRange = Range.between(5, 24, Integer::compareTo);


    public Username {
        Objects.requireNonNull(value);

        if (!charactersRange.contains(value.length())) {
            throw new IllegalArgumentException(
                    "Username must be between " + charactersRange.getMinimum() + " and " + charactersRange.getMaximum() +
                            " characters long");
        }
    }


    public static Username from(@NonNull final String value) {
        return new Username(value);
    }
}
