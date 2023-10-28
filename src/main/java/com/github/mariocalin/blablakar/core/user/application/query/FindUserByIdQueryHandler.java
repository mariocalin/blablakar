package com.github.mariocalin.blablakar.core.user.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FindUserByIdQueryHandler implements QueryHandler<Optional<User>, FindUserByIdQuery> {

    private final UserRepository userRepository;

    @Autowired
    public FindUserByIdQueryHandler(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> handle(final FindUserByIdQuery query) {
        return this.userRepository.findById(query.getUserId());
    }
}
