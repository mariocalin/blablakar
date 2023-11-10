package com.github.mariocalin.blablakar.core.user.infrastructure;

import com.github.mariocalin.blablakar.core.user.application.PasswordEncoder;
import com.github.mariocalin.blablakar.core.user.domain.Password;
import org.springframework.stereotype.Component;

@Component
public class SpringPasswordEncoder implements PasswordEncoder {

    private final org.springframework.security.crypto.password.PasswordEncoder springImplementation;

    public SpringPasswordEncoder(final org.springframework.security.crypto.password.PasswordEncoder springImplementation) {
        this.springImplementation = springImplementation;
    }

    @Override
    public String encode(final Password rawPassword) {
        return this.springImplementation.encode(rawPassword.value());
    }
}
