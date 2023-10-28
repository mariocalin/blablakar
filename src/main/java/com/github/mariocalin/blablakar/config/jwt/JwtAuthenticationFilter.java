package com.github.mariocalin.blablakar.config.jwt;

import java.io.IOException;

import com.github.mariocalin.blablakar.config.security.UserSubjectDetails;
import com.github.mariocalin.blablakar.core.auth.infrastructure.jwt.TokenProvider;
import com.github.mariocalin.blablakar.core.user.infrastructure.SpringUserSubject;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final TokenProvider tokenProvider;

  private final UserSubjectDetails userDetailsService;

  public JwtAuthenticationFilter(final TokenProvider tokenProvider, final UserSubjectDetails userDetailsService) {
    this.tokenProvider = tokenProvider;
    this.userDetailsService = userDetailsService;
  }

  @Override
  protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain)
      throws ServletException, IOException {
    try {
      final String jwt = getJwtFromRequest(request);

      if (tokenProvider.validateToken(jwt)) {
        final String userId = tokenProvider.getUserIdFromToken(jwt);

        final SpringUserSubject springUserSubject = userDetailsService.loadUserById(userId);
        final UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(springUserSubject, null,
            springUserSubject.getAuthorities());
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        SecurityContextHolder.getContext().setAuthentication(authentication);
      }
    } catch (final Exception ex) {
      // Log any error that occurred during authentication
    }

    filterChain.doFilter(request, response);
  }

  private String getJwtFromRequest(final HttpServletRequest request) {
    final String bearerToken = request.getHeader("Authorization");
    if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
      return bearerToken.substring(7);
    }
    return null;
  }

}
