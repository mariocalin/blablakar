package com.github.mariocalin.blablakar.app.config.jwt;

import com.github.mariocalin.blablakar.app.auth.in.jwt.TokenProvider;
import java.time.Clock;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/**
 * The tokens are signed with HS256 and a shared secret. Spring Boot only configures a {@link
 * JwtDecoder} for public keys, so this class creates both the decoder and the encoder.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

  static final MacAlgorithm ALGORITHM = MacAlgorithm.HS256;
  private static final int MIN_KEY_BYTES = 32;

  @Bean
  public JwtDecoder jwtDecoder(final JwtProperties properties, final Clock clock) {
    final NimbusJwtDecoder decoder =
        NimbusJwtDecoder.withSecretKey(signingKey(properties.secret()))
            .macAlgorithm(ALGORITHM)
            .build();
    final var timestampValidator = new JwtTimestampValidator();
    timestampValidator.setClock(clock);
    decoder.setJwtValidator(JwtValidators.createDefaultWithValidators(List.of(timestampValidator)));
    return decoder;
  }

  @Bean
  public JwtEncoder jwtEncoder(final JwtProperties properties) {
    return NimbusJwtEncoder.withSecretKey(signingKey(properties.secret()))
        .algorithm(ALGORITHM)
        .build();
  }

  @Bean
  public TokenProvider tokenProvider(
      final JwtEncoder jwtEncoder, final Clock clock, final JwtProperties properties) {
    return new TokenProvider(jwtEncoder, clock, properties.expiration());
  }

  /** Nimbus checks the length of the key only when it signs, so a short key would fail at login. */
  private static SecretKey signingKey(final String secret) {
    final byte[] key = Base64.getDecoder().decode(secret);
    if (key.length < MIN_KEY_BYTES) {
      throw new IllegalStateException("jwt.secret must be a Base64 key of at least 256 bits");
    }
    return new SecretKeySpec(key, ALGORITHM.getName());
  }
}
