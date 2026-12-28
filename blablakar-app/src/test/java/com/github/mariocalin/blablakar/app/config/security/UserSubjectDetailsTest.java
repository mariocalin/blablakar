package com.github.mariocalin.blablakar.app.config.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.HashedPassword;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class UserSubjectDetailsTest {

  private final UserRepository userRepository = mock(UserRepository.class);
  private final UserSubjectDetails userSubjectDetails = new UserSubjectDetails(userRepository);

  @Test
  void loads_a_registered_user_by_email() {
    final var user =
        new User(
            UserId.generate(),
            Email.from("jane@mail.com"),
            Username.from("janedoe"),
            HashedPassword.from("hash"));
    when(userRepository.findByEmail(Email.from("jane@mail.com"))).thenReturn(Optional.of(user));

    assertThat(userSubjectDetails.loadUserByUsername("jane@mail.com").getUsername())
        .isEqualTo("jane@mail.com");
  }

  @Test
  void an_email_that_is_not_registered_is_not_found() {
    when(userRepository.findByEmail(Email.from("jane@mail.com"))).thenReturn(Optional.empty());

    assertThatThrownBy(() -> userSubjectDetails.loadUserByUsername("jane@mail.com"))
        .isInstanceOf(UsernameNotFoundException.class);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "janedoe", "jane@"})
  void a_text_that_is_not_an_email_is_not_found(final String email) {
    assertThatThrownBy(() -> userSubjectDetails.loadUserByUsername(email))
        .isInstanceOf(UsernameNotFoundException.class);

    verifyNoInteractions(userRepository);
  }
}
