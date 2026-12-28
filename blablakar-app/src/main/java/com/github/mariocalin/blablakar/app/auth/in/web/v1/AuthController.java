package com.github.mariocalin.blablakar.app.auth.in.web.v1;

import com.github.mariocalin.blablakar.app.auth.in.jwt.TokenProvider;
import com.github.mariocalin.blablakar.app.config.openapi.OpenApiConfig;
import com.github.mariocalin.blablakar.app.shared.web.UnauthorizedResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Gives a token to a user who sends their username and password with HTTP Basic. Spring Security
 * checks them before this controller, so it only gets authenticated users.
 */
@Tag(name = "Authentication")
@RestController
public class AuthController {

  private final TokenProvider tokenProvider;

  public AuthController(final TokenProvider tokenProvider) {
    this.tokenProvider = tokenProvider;
  }

  @ApiResponse(responseCode = "200", description = "The token")
  @UnauthorizedResponse
  @SecurityRequirement(name = OpenApiConfig.CREDENTIALS)
  @PostMapping(value = "/api/token", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<AccessTokenResource> createToken(final Authentication authentication) {
    return ResponseEntity.ok(AccessTokenResource.from(tokenProvider.generateToken(authentication)));
  }
}
