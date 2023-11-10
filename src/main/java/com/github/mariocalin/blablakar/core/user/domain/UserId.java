package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import org.springframework.lang.NonNull;

import java.util.Objects;

public record UserId(Identifier value) {

    public UserId {
        Objects.requireNonNull(value, "value must not be null");
    }

    public static UserId from(@NonNull final String userId) {
        return new UserId(IdentifierProvider.from(userId));
    }

}
