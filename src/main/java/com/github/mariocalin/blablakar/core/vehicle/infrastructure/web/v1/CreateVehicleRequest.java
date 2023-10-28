package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import java.time.LocalDate;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateVehicleRequest(@NotEmpty String model, @NotNull @Min(0) Integer seats,
                                   @NotNull LocalDate registrationDate, @NotEmpty String licensePlate) {

}