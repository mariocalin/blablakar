package com.github.mariocalin.blablakar.core.user.application.query;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import java.util.Optional;

/** Finds the email of a user, for the features that write to a user. */
public record FindUserEmailByIdQuery(UserId userId) implements Query<Optional<String>> {

  public FindUserEmailByIdQuery {
    requireNonNull(userId, "userId must not be null");
  }
}
