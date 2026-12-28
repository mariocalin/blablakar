package com.github.mariocalin.blablakar.core.user.application.query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.UserMother;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UserExistsQueryHandlerTest {

  private final UserRepository userRepository = mock(UserRepository.class);
  private final UserExistsQueryHandler sut = new UserExistsQueryHandler(userRepository);

  @Test
  void a_registered_user_exists() {
    final var user = UserMother.createUser();
    when(userRepository.findById(user.userId())).thenReturn(Optional.of(user));

    final var exists = sut.handle(new UserExistsQuery(user.userId()));

    assertThat(exists).isTrue();
  }

  @Test
  void an_unknown_user_does_not_exist() {
    final var userId = UserId.generate();
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    final var exists = sut.handle(new UserExistsQuery(userId));

    assertThat(exists).isFalse();
  }
}
