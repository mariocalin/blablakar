package com.github.mariocalin.blablakar.config.security;

import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.User;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.user.domain.Username;
import com.github.mariocalin.blablakar.core.user.infrastructure.SpringUserSubject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserSubjectDetails implements UserDetailsService {

    private final UserRepository userRepository;

    @Autowired
    public UserSubjectDetails(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(final String username) throws UsernameNotFoundException {
        return this.userRepository.findByUsername(Username.from(username)).map(this::fromUser)
                .orElseThrow(() -> new UsernameNotFoundException("User with username not found: " + username));
    }

    public SpringUserSubject loadUserById(final String userId) {
        return this.userRepository.findById(UserId.from(userId)).map(this::fromUser)
                .orElseThrow(() -> new UsernameNotFoundException("User with id not found: " + userId));
    }

    private SpringUserSubject fromUser(final User user) {
        return new SpringUserSubject(user.getUserId().value().getPlainValue(), user.getUserName().value(), user.getPassword().value(),
                Collections.emptyList());
    }
}
