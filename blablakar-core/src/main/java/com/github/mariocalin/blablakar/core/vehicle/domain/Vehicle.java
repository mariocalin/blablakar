package com.github.mariocalin.blablakar.core.vehicle.domain;

import static org.apache.commons.lang3.builder.ToStringStyle.JSON_STYLE;

import com.github.mariocalin.blablakar.core.arch.Traced;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import java.util.Objects;
import org.apache.commons.lang3.builder.ToStringBuilder;

public record Vehicle(
    @Traced VehicleId id,
    UserId ownerId,
    VehicleModel model,
    VehicleSeats seats,
    VehicleRegistrationDate registrationDate,
    LicensePlate licensePlate) {

  public Vehicle {
    Objects.requireNonNull(id, "id must not be null");
    Objects.requireNonNull(ownerId, "ownerId must not be null");
    Objects.requireNonNull(model, "model must not be null");
    Objects.requireNonNull(seats, "seats must not be null");
    Objects.requireNonNull(registrationDate, "registrationDate must not be null");
    Objects.requireNonNull(licensePlate, "licensePlate must not be null");
  }

  public Vehicle withLicensePlate(final LicensePlate licensePlate) {
    return new Vehicle(id, ownerId, model, seats, registrationDate, licensePlate);
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, JSON_STYLE)
        .append("id", id)
        .append("ownerId", ownerId)
        .append("model", model)
        .append("licensePlate", licensePlate)
        .append("seats", seats)
        .append("registrationDate", registrationDate)
        .toString();
  }
}
