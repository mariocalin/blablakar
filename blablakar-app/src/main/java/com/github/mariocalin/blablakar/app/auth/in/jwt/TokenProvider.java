package com.github.mariocalin.blablakar.app.auth.in.jwt;

import com.github.mariocalin.blablakar.app.shared.security.SpringUserSubject;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

/** Issues the token of a user who logs in. Spring Security checks it in every other request. */
public class TokenProvider {

  private final JwtEncoder jwtEncoder;
  private final Clock clock;
  private final Duration expiration;

  public TokenProvider(final JwtEncoder jwtEncoder, final Clock clock, final Duration expiration) {
    this.jwtEncoder = jwtEncoder;
    this.clock = clock;
    this.expiration = expiration;
  }

  /** The subject of the token is the id of the user, which {@code currentUser()} reads. */
  public Jwt generateToken(final Authentication authentication) {
    final var user = (SpringUserSubject) Objects.requireNonNull(authentication.getPrincipal());
    final Instant now = clock.instant();
    final JwtClaimsSet claims =
        JwtClaimsSet.builder()
            .subject(user.getUserId())
            .issuedAt(now)
            .expiresAt(now.plus(expiration))
            .build();

    return jwtEncoder.encode(JwtEncoderParameters.from(claims));
  }
}
