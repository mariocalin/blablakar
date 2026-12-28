package com.github.mariocalin.blablakar.app.auth.in.web.v1;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.mariocalin.blablakar.app.auth.in.jwt.TokenProvider;
import com.github.mariocalin.blablakar.app.shared.security.SpringUserSubject;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class AuthControllerTest {

  private static final Instant NOW = Instant.parse("2030-01-01T10:00:00Z");

  private final TokenProvider tokenProvider = mock(TokenProvider.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new AuthController(tokenProvider)).build();

  @Test
  void createToken_forAuthenticatedUser_returnsTheTokenAsRfc6749Says() throws Exception {
    final var user = new SpringUserSubject("user-id", "janedoe", "hash", List.of());
    final var authentication =
        UsernamePasswordAuthenticationToken.authenticated(user, null, user.getAuthorities());
    when(tokenProvider.generateToken(authentication)).thenReturn(tokenValidFor(3600));

    mockMvc
        .perform(post("/api/token").principal(authentication))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.access_token").value("token-value"))
        .andExpect(jsonPath("$.token_type").value("Bearer"))
        .andExpect(jsonPath("$.expires_in").value(3600));
  }

  private static Jwt tokenValidFor(final long seconds) {
    return Jwt.withTokenValue("token-value")
        .header("alg", "HS256")
        .subject("user-id")
        .issuedAt(NOW)
        .expiresAt(NOW.plusSeconds(seconds))
        .build();
  }
}
