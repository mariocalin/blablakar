package com.github.mariocalin.blablakar.core.shared.web;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import com.github.mariocalin.blablakar.core.user.infrastructure.SpringUserSubject;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;


public abstract class RestBaseController {

    protected QueryBus queryBus;
    protected CommandBus commandBus;

    protected RestBaseController(final QueryBus queryBus, final CommandBus commandBus) {
        this.queryBus = queryBus;
        this.commandBus = commandBus;
    }

    protected UserId currentUser() {
        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getPrincipal).map(SpringUserSubject.class::cast)
                .map(springUserSubject -> new UserId(Identifier.from(springUserSubject.getUserId()))).orElseThrow(
                        () -> new IllegalCallerException(
                                "Calling authenticated method when user is not authenticated"));
    }

}
