package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.User;
import java.util.Optional;

public class FindUserByIdQueryHandler implements QueryHandler<Optional<User>, FindUserByIdQuery> {

  private final UserRepository userRepository;

  public FindUserByIdQueryHandler(final UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public Optional<User> handle(final FindUserByIdQuery query) {
    return this.userRepository.findById(query.userId());
  }
}
