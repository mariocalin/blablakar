package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.shared.validation.ValidIdentifier;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDateTime;

public record CreateTripRequest(@ValidIdentifier String vehicleId, @NotNull LocalDateTime date,
                                @NotNull LocationRequest origin, @NotNull LocationRequest destination,
                                @NotEmpty @Length(min = 0, max = 200) String name) {
}
