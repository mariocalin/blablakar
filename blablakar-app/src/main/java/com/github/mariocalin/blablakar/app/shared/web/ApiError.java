package com.github.mariocalin.blablakar.app.shared.web;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Objects;

public record ApiError(
    OffsetDateTime timestamp, String reason, String type, Map<String, String> error) {

  public static final String WRONG_PARAMETERS = "WRONG_PARAMETERS";
  public static final String NOT_FOUND = "NOT_FOUND";
  public static final String INTERNAL_ERROR = "INTERNAL_ERROR";

  public ApiError {
    Objects.requireNonNull(timestamp);
    Objects.requireNonNull(type);
    Objects.requireNonNull(reason);
    error = Map.copyOf(error);
  }

  public static ApiError of(
      final String type, final String reason, final String key, final String value) {
    return new ApiError(OffsetDateTime.now(ZoneOffset.UTC), reason, type, Map.of(key, value));
  }

  public static ApiError of(final String type, final String reason) {
    return new ApiError(OffsetDateTime.now(ZoneOffset.UTC), reason, type, Map.of());
  }
}
