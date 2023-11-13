package com.github.mariocalin.blablakar.core.user.application.command;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.springframework.lang.NonNull;

import java.util.Objects;

public record RegisterUserCommand(@NonNull Email email, @NonNull Username userName, @NonNull Password password) implements Command {

    public RegisterUserCommand {
        Objects.requireNonNull(email);
        Objects.requireNonNull(userName);
        Objects.requireNonNull(password);
    }
}
