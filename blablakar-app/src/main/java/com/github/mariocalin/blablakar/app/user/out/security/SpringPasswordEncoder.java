package com.github.mariocalin.blablakar.app.user.out.security;

import com.github.mariocalin.blablakar.core.user.application.PasswordEncoder;
import com.github.mariocalin.blablakar.core.user.domain.HashedPassword;
import com.github.mariocalin.blablakar.core.user.domain.PlainPassword;
import org.springframework.stereotype.Component;

@Component
public class SpringPasswordEncoder implements PasswordEncoder {

  private final org.springframework.security.crypto.password.PasswordEncoder springImplementation;

  public SpringPasswordEncoder(
      final org.springframework.security.crypto.password.PasswordEncoder springImplementation) {
    this.springImplementation = springImplementation;
  }

  @Override
  public HashedPassword encode(final PlainPassword rawPassword) {
    return HashedPassword.from(this.springImplementation.encode(rawPassword.value()));
  }
}
