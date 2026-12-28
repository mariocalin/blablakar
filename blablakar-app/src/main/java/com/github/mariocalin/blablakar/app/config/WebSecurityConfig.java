package com.github.mariocalin.blablakar.app.config;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import com.github.mariocalin.blablakar.app.config.security.LoginEntryPoint;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.OAuth2ProtectedResourceMetadata;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Two filter chains, as the JWT login sample of Spring Security does. The email and password are
 * only accepted to get a token, and the token is the only way to use the rest of the API.
 *
 * <p>Spring Security checks the email and password with the {@code UserDetailsService} and the
 * {@link PasswordEncoder} beans, so there is no {@code AuthenticationProvider} here.
 */
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

  /** {@code POST /api/token} with HTTP Basic. {@link LoginEntryPoint} answers when it fails. */
  @Bean
  @Order(1)
  public SecurityFilterChain tokenFilterChain(
      final HttpSecurity http,
      @Qualifier("handlerExceptionResolver") final HandlerExceptionResolver exceptionResolver)
      throws Exception {
    http.securityMatcher("/api/token")
        .authorizeHttpRequests(request -> request.anyRequest().authenticated())
        .csrf(csrf -> csrf.disable())
        .sessionManagement(manager -> manager.sessionCreationPolicy(STATELESS))
        .httpBasic(basic ->
            basic.authenticationEntryPoint(new LoginEntryPoint("Blablakar", exceptionResolver)));
    return http.build();
  }

  /**
   * The rest of the API. The resource server checks the bearer token of each request with the
   * {@code JwtDecoder} of {@code JwtConfig}, and answers 401 when it is missing or not valid.
   *
   * <p>Every path of the API starts with {@code /api/}, and needs a token. The other paths are the
   * SPA of {@code blablakar-web}, which the browser loads before the user logs in, so their {@code
   * GET} is public. Any other method outside the API is denied.
   *
   * <p>The original request was already authorized when Spring forwards an error to {@code /error},
   * so the error dispatch is public. Otherwise this chain would answer the error page with its own
   * 401, and replace the {@code WWW-Authenticate} header of the token chain.
   */
  @Bean
  @Order(2)
  public SecurityFilterChain apiFilterChain(final HttpSecurity http) throws Exception {
    http.authorizeHttpRequests(request ->
            request
                .dispatcherTypeMatchers(DispatcherType.ERROR)
                .permitAll()
                .requestMatchers("/api/v1/user/register")
                .permitAll()
                .requestMatchers("/api/**")
                .authenticated()
                .requestMatchers(HttpMethod.GET)
                .permitAll()
                .anyRequest()
                .denyAll())
        .csrf(csrf -> csrf.disable())
        .sessionManagement(manager -> manager.sessionCreationPolicy(STATELESS))
        .oauth2ResourceServer(resourceServer ->
            resourceServer
                .jwt(Customizer.withDefaults())
                .protectedResourceMetadata(metadata ->
                    metadata.protectedResourceMetadataCustomizer(
                        WebSecurityConfig::describeTokens)));
    return http.build();
  }

  /**
   * Spring Security publishes the metadata of RFC 9728 at {@code
   * /.well-known/oauth-protected-resource}, and claims by default that the tokens are bound to the
   * TLS certificate of the client. They are not: they are only signed with HS256.
   */
  private static void describeTokens(final OAuth2ProtectedResourceMetadata.Builder metadata) {
    metadata.tlsClientCertificateBoundAccessTokens(false);
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}
