package com.github.mariocalin.blablakar.core.user.application.command;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.PlainPassword;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import java.util.Objects;

public record RegisterUserCommand(Email email, Username userName, PlainPassword password)
    implements Command<User, RegisterUserCommandHandlerError> {

  public RegisterUserCommand {
    Objects.requireNonNull(email);
    Objects.requireNonNull(userName);
    Objects.requireNonNull(password);
  }
}
