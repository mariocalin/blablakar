package com.github.mariocalin.blablakar.app.config.security;

import com.github.mariocalin.blablakar.app.shared.security.SpringUserSubject;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import com.github.mariocalin.blablakar.core.user.domain.User;
import java.util.Collections;
import java.util.Optional;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Users log in with their email, which HTTP Basic sends in the username field. */
@Service
public class UserSubjectDetails implements UserDetailsService {

  private final UserRepository userRepository;

  public UserSubjectDetails(final UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  /** The login does not use the buses, so it opens the transaction that the repository needs. */
  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(final String email) throws UsernameNotFoundException {
    return emailOf(email)
        .flatMap(this.userRepository::findByEmail)
        .map(this::fromUser)
        .orElseThrow(() -> new UsernameNotFoundException("User with email not found: " + email));
  }

  /**
   * A text that is not a valid email cannot belong to a user. Spring Security only hides a {@link
   * UsernameNotFoundException} as wrong credentials: any other exception becomes a 500.
   */
  private static Optional<Email> emailOf(final String email) {
    try {
      return Optional.of(Email.from(email));
    } catch (final IllegalArgumentException e) {
      return Optional.empty();
    }
  }

  private SpringUserSubject fromUser(final User user) {
    return new SpringUserSubject(
        user.userId().value().toString(),
        user.email().value(),
        user.password().value(),
        Collections.emptyList());
  }
}
