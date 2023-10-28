package com.github.mariocalin.blablakar.core.user.infrastructure.persistence;

import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class InMemoryUserRepository implements UserRepository {

    private volatile Set<User> userSet;

    public InMemoryUserRepository() {
        this.userSet = Collections.synchronizedSet(new HashSet<>());
    }

    @Override
    public void create(final User user) {
        if (userSet.contains(user)) {
            throw new IllegalArgumentException("User already exists");
        }

        userSet.add(user);
    }

    @Override
    public Optional<User> findById(final UserId userId) {
        return userSet.stream().filter(u -> u.getUserId().equals(userId)).findFirst();
    }

    @Override
    public Optional<User> findByUsername(final Username username) {
        return userSet.stream().filter(u -> u.getUserName().equals(username)).findFirst();
    }
}
