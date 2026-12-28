package com.github.mariocalin.blablakar.app.config.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Answers the logins that fail. Wrong credentials get the 401 of HTTP Basic. When the application
 * cannot check them, for example because the database is down, {@code ApiExceptionHandler} answers a
 * 500, as in the rest of the API.
 */
public class LoginEntryPoint extends BasicAuthenticationEntryPoint {

  private static final Logger logger = LoggerFactory.getLogger(LoginEntryPoint.class);

  private final HandlerExceptionResolver exceptionResolver;

  public LoginEntryPoint(final String realmName, final HandlerExceptionResolver exceptionResolver) {
    setRealmName(realmName);
    this.exceptionResolver = exceptionResolver;
  }

  @Override
  public void commence(
      final HttpServletRequest request,
      final HttpServletResponse response,
      final AuthenticationException failure)
      throws IOException {
    if (failure instanceof AuthenticationServiceException) {
      exceptionResolver.resolveException(request, response, null, failure);
      return;
    }
    // Only the type: the user can have written the password in the field of the email
    logger.info("Login rejected: {}", failure.getClass().getSimpleName());
    super.commence(request, response, failure);
  }
}
