package com.github.mariocalin.blablakar.core.shared.web;

import org.springframework.lang.NonNull;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

public record ApiError(@NonNull LocalDateTime timestamp, @NonNull String reason, @NonNull String type, @NonNull Map<String, String> error) {

    public ApiError {
        Objects.requireNonNull(timestamp);
        Objects.requireNonNull(type);
        Objects.requireNonNull(error);
        Objects.requireNonNull(reason);
    }

    public static ApiError of(final String type, final String reason, final String key, final String value) {
        return new ApiError(LocalDateTime.now(), reason, type, Map.of(key, value));
    }

}
