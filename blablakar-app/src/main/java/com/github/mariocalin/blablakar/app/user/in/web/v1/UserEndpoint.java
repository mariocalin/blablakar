package com.github.mariocalin.blablakar.app.user.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.web.ApiErrorResponses;
import com.github.mariocalin.blablakar.app.shared.web.NotFoundResponse;
import com.github.mariocalin.blablakar.app.shared.web.UnauthorizedResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Users")
@ApiErrorResponses
@RequestMapping(value = "/api/v1/user", produces = "application/json")
public interface UserEndpoint {

  @ApiResponse(responseCode = "201", description = "Created")
  @SecurityRequirements // It is public
  @PostMapping(value = "/register", consumes = "application/json", produces = "application/json")
  ResponseEntity<UserResource> registerUser(
      @Valid @RequestBody RegisterUserRequest registerUserRequest);

  @ApiResponse(responseCode = "200", description = "Found")
  @NotFoundResponse
  @UnauthorizedResponse
  @GetMapping
  ResponseEntity<UserResource> getCurrentUserInformation();
}
