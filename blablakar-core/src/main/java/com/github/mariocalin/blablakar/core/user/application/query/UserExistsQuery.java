package com.github.mariocalin.blablakar.core.user.application.query;

import static java.util.Objects.requireNonNull;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;

/** Tells whether a user exists, for the features that refer to a user. */
public record UserExistsQuery(UserId userId) implements Query<Boolean> {

  public UserExistsQuery {
    requireNonNull(userId, "userId must not be null");
  }
}
