package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.springframework.lang.NonNull;

import java.util.Objects;
import java.util.Optional;

public record FindUserByUsernameQuery(@NonNull Username username) implements Query<Optional<User>> {
    
    public FindUserByUsernameQuery {
        Objects.requireNonNull(username);
    }
}
