package com.github.mariocalin.blablakar.core.user.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

  public UserResource toUserDTO(final User user) {
    return new UserResource(user.getUserId().getPlainValue(), user.getEmail().value, user.getUserName().value);
  }
}
