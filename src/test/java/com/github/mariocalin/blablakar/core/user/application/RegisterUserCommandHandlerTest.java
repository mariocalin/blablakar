package com.github.mariocalin.blablakar.core.user.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommand;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommandHandler;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RegisterUserCommandHandlerTest {

  private final RegisterUserCommandHandler sut;

  private final UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  RegisterUserCommandHandlerTest() {
    this.userRepository = mock(UserRepository.class);
    this.passwordEncoder = mock(PasswordEncoder.class);
    this.sut = new RegisterUserCommandHandler(this.userRepository, passwordEncoder);
  }

  @Test
  @DisplayName("Create a new user")
  void create_user_and_call_repository_create_method() {
    // Given
    final var registerUserCommand = new RegisterUserCommand(Email.from("mario@email.com"),
        Username.from("mariocalin"), Password.from("testpasss"));
    doNothing().when(this.userRepository).create(any());
    doReturn("encoded").when(this.passwordEncoder).encode(any());

    // When
    final var result = this.sut.handle(registerUserCommand);

    // Then
    assertThat(result.isSuccess()).isTrue();
    final var userCreated = result.getSuccessValue();

    assertThat(userCreated.getUserName()).isEqualTo(registerUserCommand.getUserName());
    assertThat(userCreated.getEmail()).isEqualTo(registerUserCommand.getEmail());
    assertThat(userCreated.getPassword()).isEqualTo(Password.from("encoded"));
    assertThat(userCreated.getUserId()).isNotNull();

    verify(this.userRepository).create(userCreated);
    verify(this.passwordEncoder).encode(registerUserCommand.getPassword());
  }
}
