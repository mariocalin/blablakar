package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.Username;

import java.util.Optional;

public class FindUserByUsernameQuery extends Query<Optional<User>> {

    private final Username username;

    public FindUserByUsernameQuery(final Username username) {
        this.username = username;
    }

    public Username getUsername() {
        return username;
    }
}
