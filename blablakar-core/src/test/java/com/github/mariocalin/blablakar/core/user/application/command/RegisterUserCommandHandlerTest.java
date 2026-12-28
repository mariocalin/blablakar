package com.github.mariocalin.blablakar.core.user.application.command;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.user.UserMother;
import com.github.mariocalin.blablakar.core.user.application.CreateUserError;
import com.github.mariocalin.blablakar.core.user.application.PasswordEncoder;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.HashedPassword;
import com.github.mariocalin.blablakar.core.user.domain.PlainPassword;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import com.github.mariocalin.blablakar.utils.ResultAssert;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RegisterUserCommandHandlerTest {

  private static final HashedPassword HASHED_PASSWORD = HashedPassword.from("encoded");

  private final RegisterUserCommand command =
      new RegisterUserCommand(
          Email.from("mario@email.com"),
          Username.from("mariocalin"),
          PlainPassword.from("testpasss"));
  private final UserRepository userRepository = mock(UserRepository.class);
  private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
  private final RegisterUserCommandHandler sut =
      new RegisterUserCommandHandler(userRepository, passwordEncoder);

  @Test
  void a_new_user_is_stored_with_the_password_hashed() {
    when(passwordEncoder.encode(command.password())).thenReturn(HASHED_PASSWORD);
    when(userRepository.create(any()))
        .thenAnswer(invocation -> Result.ok(invocation.getArgument(0)));

    final var result = sut.handle(command);

    final var user = ResultAssert.assertThat(result).isOk().value();
    assertThat(user.userId()).isNotNull();
    assertThat(user.userName()).isEqualTo(command.userName());
    assertThat(user.email()).isEqualTo(command.email());
    assertThat(user.password()).isEqualTo(HASHED_PASSWORD);
    verify(userRepository).create(user);
  }

  @Test
  void the_username_cannot_belong_to_another_user() {
    when(userRepository.findByUsername(command.userName()))
        .thenReturn(Optional.of(UserMother.createUser()));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(RegisterUserCommandHandlerError.USER_ALREADY_EXISTS);
    verify(userRepository, never()).create(any());
  }

  @Test
  void the_email_cannot_belong_to_another_user() {
    when(userRepository.findByEmail(command.email()))
        .thenReturn(Optional.of(UserMother.createUser()));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(RegisterUserCommandHandlerError.USER_ALREADY_EXISTS);
    verify(userRepository, never()).create(any());
  }

  @Test
  void the_registration_is_rejected_when_another_user_takes_the_email_at_the_same_time() {
    when(passwordEncoder.encode(command.password())).thenReturn(HASHED_PASSWORD);
    when(userRepository.create(any()))
        .thenReturn(Result.error(CreateUserError.USER_ALREADY_EXISTS));

    final var result = sut.handle(command);

    ResultAssert.assertThat(result).isError(RegisterUserCommandHandlerError.USER_ALREADY_EXISTS);
  }
}
