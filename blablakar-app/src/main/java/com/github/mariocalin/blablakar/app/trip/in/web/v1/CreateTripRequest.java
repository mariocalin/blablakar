package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.validation.ValidIdentifier;
import com.github.mariocalin.blablakar.app.trip.in.web.validation.ValidTripDate;
import com.github.mariocalin.blablakar.app.trip.in.web.validation.ValidTripName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

public record CreateTripRequest(
    @ValidIdentifier @Schema(format = "uuid") String vehicleId,
    @NotNull @ValidTripDate OffsetDateTime date,
    @NotNull @Valid LocationRequest origin,
    @NotNull @Valid LocationRequest destination,
    @ValidTripName @Schema(minLength = 1, maxLength = 200) String name,
    @Nullable @Positive Integer seats) {}
