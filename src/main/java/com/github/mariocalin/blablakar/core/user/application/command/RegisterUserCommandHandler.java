package com.github.mariocalin.blablakar.core.user.application.command;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import com.github.mariocalin.blablakar.core.shared.IdentifierProvider;
import com.github.mariocalin.blablakar.core.user.application.PasswordEncoder;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class RegisterUserCommandHandler implements CommandHandler<RegisterUserCommand, User, RegisterUserCommandHandlerError> {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public RegisterUserCommandHandler(final UserRepository userRepository, final PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public CommandResult<User, RegisterUserCommandHandlerError> handle(final RegisterUserCommand command) {
        final var plainPassword = command.getPassword();
        final var encryptedPassword = Password.from(passwordEncoder.encode(plainPassword));

        final var user = new User(new UserId(IdentifierProvider.provide()), command.getEmail(), command.getUserName(), encryptedPassword);

        try {
            this.userRepository.create(user);
        } catch (final IllegalArgumentException e) {
            return CommandResult.error(RegisterUserCommandHandlerError.USER_ALREADY_EXISTS);
        }

        return CommandResult.ok(user);
    }
}
