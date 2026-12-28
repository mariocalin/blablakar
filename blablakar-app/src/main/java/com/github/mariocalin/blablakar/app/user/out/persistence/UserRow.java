package com.github.mariocalin.blablakar.app.user.out.persistence;

import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.HashedPassword;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** A row of the table of users. */
@Table("users")
record UserRow(@Id UUID id, String email, String username, String password) {

  static UserRow from(final User user) {
    return new UserRow(
        user.userId().value(),
        user.email().value(),
        user.userName().value(),
        user.password().value());
  }

  User toUser() {
    return new User(
        new UserId(id), Email.from(email), Username.from(username), HashedPassword.from(password));
  }
}
