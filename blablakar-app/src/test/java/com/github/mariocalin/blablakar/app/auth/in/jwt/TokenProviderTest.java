package com.github.mariocalin.blablakar.app.auth.in.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.mariocalin.blablakar.app.config.jwt.JwtConfig;
import com.github.mariocalin.blablakar.app.config.jwt.JwtProperties;
import com.github.mariocalin.blablakar.app.shared.security.SpringUserSubject;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;

/** Checks the tokens with the encoder and the decoder that the application uses. */
class TokenProviderTest {

  private static final String USER_ID = "user-id";
  private static final Duration ONE_HOUR = Duration.ofHours(1);
  private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");

  // 64 bytes, as long as HS512 needs: the algorithm must not depend on the key length
  private static final String SECRET = secretOf("a");
  private static final String OTHER_SECRET = secretOf("b");

  private final JwtConfig jwtConfig = new JwtConfig();
  private final JwtDecoder decoder =
      jwtConfig.jwtDecoder(new JwtProperties(SECRET, ONE_HOUR), clockAt(NOW));

  @Test
  void the_token_has_the_id_of_the_user_as_subject() {
    final String token = tokenProvider(SECRET, NOW).generateToken(authentication()).getTokenValue();

    assertThat(decoder.decode(token).getSubject()).isEqualTo(USER_ID);
  }

  @Test
  void the_token_is_signed_with_hs256() {
    final String token = tokenProvider(SECRET, NOW).generateToken(authentication()).getTokenValue();

    assertThat(decoder.decode(token).getHeaders()).containsEntry("alg", "HS256");
  }

  @Test
  void the_token_expires_after_the_configured_time() {
    final String token = tokenProvider(SECRET, NOW).generateToken(authentication()).getTokenValue();

    assertThat(decoder.decode(token).getExpiresAt()).isEqualTo(NOW.plus(ONE_HOUR));
  }

  @Test
  void an_expired_token_is_rejected() {
    final String token =
        tokenProvider(SECRET, NOW.minus(Duration.ofHours(2)))
            .generateToken(authentication())
            .getTokenValue();

    assertThatThrownBy(() -> decoder.decode(token))
        .isInstanceOf(JwtValidationException.class)
        .hasMessageContaining("expired");
  }

  @Test
  void a_token_signed_with_another_key_is_rejected() {
    final String token =
        tokenProvider(OTHER_SECRET, NOW).generateToken(authentication()).getTokenValue();

    assertThatThrownBy(() -> decoder.decode(token))
        .isInstanceOf(BadJwtException.class)
        .hasMessageContaining("Invalid signature");
  }

  private TokenProvider tokenProvider(final String secret, final Instant now) {
    return new TokenProvider(
        jwtConfig.jwtEncoder(new JwtProperties(secret, ONE_HOUR)), clockAt(now), ONE_HOUR);
  }

  private static Clock clockAt(final Instant instant) {
    return Clock.fixed(instant, ZoneOffset.UTC);
  }

  private static Authentication authentication() {
    final var user = new SpringUserSubject(USER_ID, "testuser", "password", List.of());
    return new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
  }

  private static String secretOf(final String character) {
    return Base64.getEncoder()
        .encodeToString(character.repeat(64).getBytes(StandardCharsets.UTF_8));
  }
}
