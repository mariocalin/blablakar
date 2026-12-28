package com.github.mariocalin.blablakar.app.vehicle.in.web.v1;

import com.github.mariocalin.blablakar.app.vehicle.in.web.validation.ValidVehicleLicensePLate;
import com.github.mariocalin.blablakar.app.vehicle.in.web.validation.ValidVehicleModel;
import com.github.mariocalin.blablakar.app.vehicle.in.web.validation.ValidVehicleRegistrationDate;
import com.github.mariocalin.blablakar.app.vehicle.in.web.validation.ValidVehicleSeats;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

public record CreateVehicleRequest(
    @ValidVehicleModel @Schema(minLength = 1, maxLength = 100) String model,
    @ValidVehicleSeats @Schema(minimum = "1") Integer seats,
    @ValidVehicleLicensePLate @Schema(pattern = "^[A-Z]{2}[0-9]{4}[B-DF-HJ-NP-TV-Z]{3}$")
        String licensePlate,
    @Nullable
        @ValidVehicleRegistrationDate
        @Schema(description = "From 1900-01-01 to the current date, in UTC")
        LocalDate registrationDate) {}
