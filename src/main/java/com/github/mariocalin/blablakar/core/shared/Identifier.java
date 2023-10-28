package com.github.mariocalin.blablakar.core.shared;

import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

import java.util.UUID;

public abstract class Identifier extends ValueObject<UUID> {

    public Identifier(@NonNull final UUID value) {
        super(value);
    }

    public String getPlainValue() {
        return this.value.toString();
    }

}
