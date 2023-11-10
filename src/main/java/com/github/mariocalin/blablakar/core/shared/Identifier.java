package com.github.mariocalin.blablakar.core.shared;

import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.UUID;

public record Identifier(@NonNull UUID value) {

    public Identifier {
        Objects.requireNonNull(value);
    }

    public String getPlainValue() {
        return this.value.toString();
    }

}
