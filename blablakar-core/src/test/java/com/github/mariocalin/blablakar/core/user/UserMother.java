package com.github.mariocalin.blablakar.core.user;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.*;

public class UserMother {

  public static User createUser() {
    return new User(
        UserId.generate(),
        Email.from("test@email.com"),
        Username.from("testuser"),
        HashedPassword.from("test"));
  }
}
