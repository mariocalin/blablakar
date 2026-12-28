package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.user.domain.User;
import java.util.Optional;

public class FindUserByUsernameQueryHandler
    implements QueryHandler<Optional<User>, FindUserByUsernameQuery> {
  @Override
  public Optional<User> handle(final FindUserByUsernameQuery query) {
    return Optional.empty();
  }
}
