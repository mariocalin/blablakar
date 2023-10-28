package com.github.mariocalin.blablakar.core.user.infrastructure.web.v1;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;


@RequestMapping(value = "/v1/user", produces = "application/json")
public interface UserEndpoint {

    @PostMapping(value = "/register", consumes = "application/json", produces = "application/json")
    ResponseEntity<UserResource> registerUser(@Valid @RequestBody RegisterUserRequest registerUserRequest);

    @GetMapping
    ResponseEntity<UserResource> getCurrentUserInformation();
}
