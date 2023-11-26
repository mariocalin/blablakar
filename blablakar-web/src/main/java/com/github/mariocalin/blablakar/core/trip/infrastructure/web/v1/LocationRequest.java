package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import jakarta.validation.constraints.NotNull;

public record LocationRequest(@NotNull Double latitude, @NotNull Double longitude) {
}
