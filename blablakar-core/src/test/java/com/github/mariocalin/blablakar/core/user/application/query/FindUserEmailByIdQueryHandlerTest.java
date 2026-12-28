package com.github.mariocalin.blablakar.core.user.application.query;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.UserMother;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FindUserEmailByIdQueryHandlerTest {

  private final UserRepository userRepository = mock(UserRepository.class);
  private final FindUserEmailByIdQueryHandler sut =
      new FindUserEmailByIdQueryHandler(userRepository);

  @Test
  void the_email_of_a_user_is_found() {
    final var user = UserMother.createUser();
    when(userRepository.findById(user.userId())).thenReturn(Optional.of(user));

    final var email = sut.handle(new FindUserEmailByIdQuery(user.userId()));

    assertThat(email).contains(user.email().value());
  }

  @Test
  void a_user_that_does_not_exist_has_no_email() {
    final var userId = UserId.generate();
    when(userRepository.findById(userId)).thenReturn(Optional.empty());

    final var email = sut.handle(new FindUserEmailByIdQuery(userId));

    assertThat(email).isEmpty();
  }
}
