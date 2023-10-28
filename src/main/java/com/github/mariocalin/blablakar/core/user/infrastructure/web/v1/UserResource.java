package com.github.mariocalin.blablakar.core.user.infrastructure.web.v1;

import org.springframework.lang.NonNull;

public record UserResource(@NonNull String userId, @NonNull String email, @NonNull String userName) {
}
