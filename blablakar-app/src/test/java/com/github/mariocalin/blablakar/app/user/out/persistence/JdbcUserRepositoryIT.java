package com.github.mariocalin.blablakar.app.user.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.app.shared.persistence.RepositoryTest;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.application.CreateUserError;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.HashedPassword;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

@RepositoryTest
@Import(JdbcUserRepository.class)
class JdbcUserRepositoryIT {

  @Autowired private JdbcUserRepository sut;

  @Test
  void a_created_user_can_be_found() {
    final User user = user("jane@mail.com", "janedoe");

    final var result = sut.create(user);

    assertThat(result).isEqualTo(Result.ok(user));
    assertThat(sut.findById(user.userId())).contains(user);
    assertThat(sut.findByEmail(user.email())).contains(user);
    assertThat(sut.findByUsername(user.userName())).contains(user);
  }

  @Test
  void a_user_that_does_not_exist_is_not_found() {
    assertThat(sut.findById(UserId.generate())).isEmpty();
    assertThat(sut.findByEmail(Email.from("nobody@mail.com"))).isEmpty();
    assertThat(sut.findByUsername(Username.from("nobody"))).isEmpty();
  }

  @Test
  void two_users_cannot_have_the_same_email() {
    sut.create(user("jane@mail.com", "janedoe"));

    final var result = sut.create(user("jane@mail.com", "another"));

    assertThat(result).isEqualTo(Result.error(CreateUserError.USER_ALREADY_EXISTS));
  }

  @Test
  void two_users_cannot_have_the_same_username() {
    sut.create(user("jane@mail.com", "janedoe"));

    final var result = sut.create(user("another@mail.com", "janedoe"));

    assertThat(result).isEqualTo(Result.error(CreateUserError.USER_ALREADY_EXISTS));
  }

  @Test
  void the_case_and_the_final_spaces_of_a_username_matter() {
    final User user = user("jane@mail.com", "janedoe");
    final User upperCase = user("jane2@mail.com", "JaneDoe");
    final User withSpace = user("jane3@mail.com", "janedoe ");

    sut.create(user);
    sut.create(upperCase);
    sut.create(withSpace);

    assertThat(sut.findByUsername(user.userName())).contains(user);
    assertThat(sut.findByUsername(upperCase.userName())).contains(upperCase);
    assertThat(sut.findByUsername(withSpace.userName())).contains(withSpace);
  }

  private static User user(final String email, final String username) {
    return new User(
        UserId.generate(),
        Email.from(email),
        Username.from(username),
        HashedPassword.from("$2a$10$hash"));
  }
}
