package com.github.mariocalin.blablakar.app.config.jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * The properties {@code jwt.*}. They are validated when the application starts, so that it does not
 * start without a key.
 *
 * @param secret the key that signs the tokens, in Base64, of at least 256 bits
 * @param expiration how long a token is valid. A number without a unit is in milliseconds
 */
@Validated
@ConfigurationProperties("jwt")
public record JwtProperties(@NotBlank String secret, @NotNull Duration expiration) {}
