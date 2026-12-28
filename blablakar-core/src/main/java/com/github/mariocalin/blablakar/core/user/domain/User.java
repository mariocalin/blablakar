package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import java.util.Objects;

public record User(@Traced UserId userId, Email email, Username userName, HashedPassword password) {

  public User {
    Objects.requireNonNull(userId, "userId must not be null");
    Objects.requireNonNull(email, "email must not be null");
    Objects.requireNonNull(userName, "userName must not be null");
    Objects.requireNonNull(password, "password must not be null");
  }
}
