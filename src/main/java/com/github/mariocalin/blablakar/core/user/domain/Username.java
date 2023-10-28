package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.apache.commons.lang3.Range;
import org.springframework.lang.NonNull;

import java.util.Objects;

public class Username extends ValueObject<String> {

    private static final Range<Integer> charactersRange = Range.between(5, 24, Integer::compareTo);

    private Username(final String value) {
        super(value);
    }

    public static Username from(@NonNull final String value) {
        Objects.requireNonNull(value);

        if (!charactersRange.contains(value.length())) {
            throw new IllegalArgumentException(
                    "Username must be between " + charactersRange.getMinimum() + " and " + charactersRange.getMaximum() + " characters long");
        }

        return new Username(value);
    }
}
