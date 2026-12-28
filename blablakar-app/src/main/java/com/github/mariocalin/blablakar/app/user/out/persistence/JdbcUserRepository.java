package com.github.mariocalin.blablakar.app.user.out.persistence;

import static org.springframework.data.relational.core.query.Criteria.where;
import static org.springframework.data.relational.core.query.Query.query;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.user.application.CreateUserError;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import java.util.Optional;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class JdbcUserRepository implements UserRepository {

  private final JdbcAggregateOperations jdbc;

  public JdbcUserRepository(final JdbcAggregateOperations jdbc) {
    this.jdbc = jdbc;
  }

  @Override
  public Result<User, CreateUserError> create(final User user) {
    try {
      // Not save(): it updates the rows that already have an id
      jdbc.insert(UserRow.from(user));
    } catch (final DuplicateKeyException e) {
      return Result.error(CreateUserError.USER_ALREADY_EXISTS);
    }
    return Result.ok(user);
  }

  @Override
  public Optional<User> findById(final UserId userId) {
    return findBy("id", userId.value());
  }

  @Override
  public Optional<User> findByUsername(final Username username) {
    return findBy("username", username.value());
  }

  @Override
  public Optional<User> findByEmail(final Email email) {
    return findBy("email", email.value());
  }

  private Optional<User> findBy(final String property, final Object value) {
    return jdbc.findOne(query(where(property).is(value)), UserRow.class).map(UserRow::toUser);
  }
}
