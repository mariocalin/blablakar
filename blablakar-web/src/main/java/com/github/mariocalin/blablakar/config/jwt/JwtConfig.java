package com.github.mariocalin.blablakar.config.jwt;

import com.github.mariocalin.blablakar.config.security.UserSubjectDetails;
import com.github.mariocalin.blablakar.core.auth.infrastructure.jwt.TokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {

  @Bean
  public JwtAuthenticationFilter jwtAuthenticationFilter(final TokenProvider tokenProvider, final UserSubjectDetails userDetailsService) {
    return new JwtAuthenticationFilter(tokenProvider, userDetailsService);
  }

  @Bean
  public TokenProvider tokenProvider(@Value("${jwt.secret}") final String jwtSecret,
      @Value("${jwt.expiration}") final long jwtExpirationMs) {
    return new TokenProvider(jwtSecret, jwtExpirationMs);
  }
}
