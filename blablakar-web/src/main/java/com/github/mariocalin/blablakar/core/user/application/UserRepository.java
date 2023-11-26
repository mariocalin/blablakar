package com.github.mariocalin.blablakar.core.user.application;

import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.Username;

import java.util.Optional;

public interface UserRepository {

    /**
     * Persists a new user
     *
     * @param user User to create
     * @throws IllegalArgumentException when user already exists
     */
    void create(User user);

    Optional<User> findById(UserId userId);

    Optional<User> findByUsername(Username username);
}
