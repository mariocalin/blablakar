package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;

public class UserExistsQueryHandler implements QueryHandler<Boolean, UserExistsQuery> {

  private final UserRepository userRepository;

  public UserExistsQueryHandler(final UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Override
  public Boolean handle(final UserExistsQuery query) {
    return this.userRepository.findById(query.userId()).isPresent();
  }
}
