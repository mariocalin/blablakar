package com.github.mariocalin.blablakar.app.auth.in.web.v1;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Duration;
import java.util.Objects;
import org.springframework.security.oauth2.jwt.Jwt;

/** The successful response of a token request, as section 5.1 of RFC 6749 defines it. */
public record AccessTokenResource(
    @JsonProperty("access_token") String accessToken,
    @JsonProperty("token_type") String tokenType,
    @JsonProperty("expires_in") long expiresIn) {

  private static final String BEARER = "Bearer";

  public static AccessTokenResource from(final Jwt token) {
    final Duration lifetime =
        Duration.between(
            Objects.requireNonNull(token.getIssuedAt()),
            Objects.requireNonNull(token.getExpiresAt()));
    return new AccessTokenResource(token.getTokenValue(), BEARER, lifetime.toSeconds());
  }
}
