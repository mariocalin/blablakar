package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import java.util.Optional;

public class FindUserEmailByIdQueryHandler
    implements QueryHandler<Optional<String>, FindUserEmailByIdQuery> {

  private final UserRepository userRepository;

  public FindUserEmailByIdQueryHandler(final UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public Optional<String> handle(final FindUserEmailByIdQuery query) {
    return this.userRepository.findById(query.userId()).map(user -> user.email().value());
  }
}
