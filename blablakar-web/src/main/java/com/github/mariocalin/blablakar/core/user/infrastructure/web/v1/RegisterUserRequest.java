package com.github.mariocalin.blablakar.core.user.infrastructure.web.v1;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(@Email @NotEmpty String email,
                                  @NotEmpty @Size(min = 5, max = 24) String userName,
                                  @NotEmpty @Size(min = 6) String password) {

}

