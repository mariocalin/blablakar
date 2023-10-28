package com.github.mariocalin.blablakar.core.auth.infrastructure.v1;


import jakarta.validation.constraints.NotNull;

public record JwtRequest(@NotNull String username, @NotNull String password) {

}
