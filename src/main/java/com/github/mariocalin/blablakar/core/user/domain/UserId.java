package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.shared.IdProvider;
import com.github.mariocalin.blablakar.core.shared.Identifier;
import org.springframework.lang.NonNull;

import java.util.UUID;

public class UserId extends Identifier {
    public UserId(final UUID value) {
        super(value);
    }

    public static UserId from(@NonNull final String userId) {
        return new UserId(IdProvider.from(userId));
    }
}
