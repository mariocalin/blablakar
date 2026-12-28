package com.github.mariocalin.blablakar.core.user.application;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import java.util.Optional;

public interface UserRepository {

  /**
   * Persists a new user. It is an error if the username or the email belong to another user, also
   * when both register at the same time.
   */
  Result<User, CreateUserError> create(User user);

  Optional<User> findById(UserId userId);

  Optional<User> findByUsername(Username username);

  Optional<User> findByEmail(Email email);
}
