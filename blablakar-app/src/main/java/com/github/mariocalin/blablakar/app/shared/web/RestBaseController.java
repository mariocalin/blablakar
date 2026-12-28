package com.github.mariocalin.blablakar.app.shared.web;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

public abstract class RestBaseController {

  protected QueryBus queryBus;
  protected CommandBus commandBus;

  protected RestBaseController(final QueryBus queryBus, final CommandBus commandBus) {
    this.queryBus = queryBus;
    this.commandBus = commandBus;
  }

  /** The user of the token: its subject is the id of the user. */
  protected UserId currentUser() {
    return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
        .filter(JwtAuthenticationToken.class::isInstance)
        .map(Authentication::getName)
        .map(UserId::from)
        .orElseThrow(() ->
            new IllegalCallerException(
                "Calling authenticated method when user is not authenticated"));
  }
}
