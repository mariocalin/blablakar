package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import static java.util.Objects.requireNonNull;

import java.time.LocalDate;

import org.springframework.lang.NonNull;

public record VehicleResource(@NonNull String id, @NonNull String ownerId, @NonNull String model, @NonNull Integer seats,
                              @NonNull LocalDate registrationDate, @NonNull String licensePlate) {

  public VehicleResource {
    requireNonNull(id, "id must not be null");
    requireNonNull(ownerId, "ownerId must not be null");
    requireNonNull(model, "model must not be null");
    requireNonNull(seats, "seats must not be null");
    requireNonNull(registrationDate, "registrationDate must not be null");
    requireNonNull(licensePlate, "licensePlate must not be null");
  }

}
