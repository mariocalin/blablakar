package com.github.mariocalin.blablakar.core.user.application.command;

import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.application.CreateUserError;
import com.github.mariocalin.blablakar.core.user.application.PasswordEncoder;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;

public class RegisterUserCommandHandler
    implements CommandHandler<RegisterUserCommand, User, RegisterUserCommandHandlerError> {

  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  public RegisterUserCommandHandler(
      final UserRepository userRepository, final PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public Result<Outcome<User>, RegisterUserCommandHandlerError> handle(
      final RegisterUserCommand command) {
    if (isUsernameTaken(command.userName()) || isEmailTaken(command.email())) {
      return Result.error(RegisterUserCommandHandlerError.USER_ALREADY_EXISTS);
    }

    final var hashedPassword = passwordEncoder.encode(command.password());

    final var user =
        new User(UserId.generate(), command.email(), command.userName(), hashedPassword);

    return switch (this.userRepository.create(user)) {
      case Result.Ok(final var createdUser) -> Result.ok(Outcome.of(createdUser));
      case Result.Err(final var error) -> Result.error(mapError(error));
    };
  }

  private RegisterUserCommandHandlerError mapError(final CreateUserError error) {
    return switch (error) {
      case USER_ALREADY_EXISTS -> RegisterUserCommandHandlerError.USER_ALREADY_EXISTS;
    };
  }

  private boolean isUsernameTaken(final Username username) {
    return this.userRepository.findByUsername(username).isPresent();
  }

  private boolean isEmailTaken(final Email email) {
    return this.userRepository.findByEmail(email).isPresent();
  }
}
