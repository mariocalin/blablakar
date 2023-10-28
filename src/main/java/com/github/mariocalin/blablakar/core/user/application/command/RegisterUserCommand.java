package com.github.mariocalin.blablakar.core.user.application.command;

import java.util.Objects;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.springframework.lang.NonNull;

public class RegisterUserCommand extends Command {

  private final Email email;

  private final Username userName;

  private final Password password;

  public RegisterUserCommand(@NonNull final Email email, @NonNull final Username userName,
      @NonNull final Password password) {
    Objects.requireNonNull(email);
    Objects.requireNonNull(userName);
    Objects.requireNonNull(password);

    this.email = email;
    this.userName = userName;
    this.password = password;
  }

  public Email getEmail() {
    return email;
  }

  public Username getUserName() {
    return userName;
  }

  public Password getPassword() {
    return password;
  }

}
