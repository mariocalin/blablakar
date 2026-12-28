package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import java.util.Objects;
import java.util.Optional;

public record FindUserByUsernameQuery(Username username) implements Query<Optional<User>> {

  public FindUserByUsernameQuery {
    Objects.requireNonNull(username);
  }
}
