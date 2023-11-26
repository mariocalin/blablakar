package com.github.mariocalin.blablakar.core.shared;

import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.UUID;

public record Identifier(@NonNull UUID value) {

    public Identifier {
        Objects.requireNonNull(value);
    }

    public static Identifier provide() {
        return new Identifier(UUID.randomUUID());
    }

    public static Identifier from(@NonNull final String value) {
        Objects.requireNonNull(value);
        return new Identifier(UUID.fromString(value));
    }

    public String getPlainValue() {
        return this.value.toString();
    }

}
