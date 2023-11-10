package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateVehicleRequest(@NotEmpty String model, @NotNull @Min(0) Integer seats, @NotEmpty String licensePlate,
                                   LocalDate registrationDate) {

}