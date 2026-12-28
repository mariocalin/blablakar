package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.User;
import java.util.Objects;
import java.util.Optional;

public record FindUserByIdQuery(UserId userId) implements Query<Optional<User>> {
  public FindUserByIdQuery {
    Objects.requireNonNull(userId);
  }
}
