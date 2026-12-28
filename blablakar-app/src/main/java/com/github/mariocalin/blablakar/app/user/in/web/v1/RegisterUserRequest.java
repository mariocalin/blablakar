package com.github.mariocalin.blablakar.app.user.in.web.v1;

import com.github.mariocalin.blablakar.app.user.in.web.validation.ValidEmail;
import com.github.mariocalin.blablakar.app.user.in.web.validation.ValidPassword;
import com.github.mariocalin.blablakar.app.user.in.web.validation.ValidUsername;
import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterUserRequest(
    @ValidEmail @Schema(format = "email") String email,
    @ValidUsername @Schema(minLength = 5, maxLength = 24) String username,
    @ValidPassword @Schema(minLength = 6, maxLength = 72, description = "At most 72 bytes in UTF-8")
        String password) {}
