package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.vehicle.infrastructure.validation.ValidVehicleLicensePLate;
import com.github.mariocalin.blablakar.core.vehicle.infrastructure.validation.ValidVehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.infrastructure.validation.ValidVehicleSeats;
import org.springframework.lang.Nullable;

import java.time.LocalDate;

public record CreateVehicleRequest(@ValidVehicleModel String model, @ValidVehicleSeats Integer seats,
                                   @ValidVehicleLicensePLate String licensePlate,
                                   @Nullable LocalDate registrationDate) {

}