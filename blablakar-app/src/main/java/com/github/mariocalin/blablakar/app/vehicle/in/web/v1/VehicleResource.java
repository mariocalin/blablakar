package com.github.mariocalin.blablakar.app.vehicle.in.web.v1;

import static java.util.Objects.requireNonNull;

import java.time.LocalDate;

public record VehicleResource(
    String id,
    String ownerId,
    String model,
    Integer seats,
    LocalDate registrationDate,
    String licensePlate) {

  public VehicleResource {
    requireNonNull(id, "id must not be null");
    requireNonNull(ownerId, "ownerId must not be null");
    requireNonNull(model, "model must not be null");
    requireNonNull(seats, "seats must not be null");
    requireNonNull(registrationDate, "registrationDate must not be null");
    requireNonNull(licensePlate, "licensePlate must not be null");
  }
}
