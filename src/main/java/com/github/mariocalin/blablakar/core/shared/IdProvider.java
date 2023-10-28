package com.github.mariocalin.blablakar.core.shared;

import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.UUID;

public class IdProvider {

    public static UUID provide() {
        return UUID.randomUUID();
    }

    public static UUID from(@NonNull final String value) {
        Objects.requireNonNull(value);
        return UUID.fromString(value);
    }
}
