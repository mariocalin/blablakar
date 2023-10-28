package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.lang.NonNull;

import java.util.Objects;

import static org.apache.commons.lang3.builder.ToStringStyle.JSON_STYLE;

public class Vehicle {

    private final VehicleId id;

    private final UserId ownerId;

    private final VehicleModel model;

    private final VehicleSeats seats;

    private final VehicleRegistrationDate registrationDate;

    private final LicensePlate licensePlate;

    public Vehicle(@NonNull final VehicleId id, @NonNull final UserId ownerId, @NonNull final VehicleModel model,
                   @NonNull final VehicleSeats seats, @NonNull final VehicleRegistrationDate registrationDate,
                   @NonNull final LicensePlate licensePlate) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.ownerId = Objects.requireNonNull(ownerId, "ownerId must not be null");
        this.model = Objects.requireNonNull(model, "model must not be null");
        this.seats = Objects.requireNonNull(seats, "seats must not be null");
        this.registrationDate = Objects.requireNonNull(registrationDate, "registrationDate must not be null");
        this.licensePlate = Objects.requireNonNull(licensePlate, "licensePlate must not be null");
    }

    public Identifier getId() {
        return id;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public VehicleModel getModel() {
        return model;
    }

    public VehicleSeats getSeats() {
        return seats;
    }

    public VehicleRegistrationDate getRegistrationDate() {
        return registrationDate;
    }

    public LicensePlate getLicensePlate() {
        return licensePlate;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        final Vehicle vehicle = (Vehicle) o;
        return Objects.equals(id, vehicle.id) && Objects.equals(ownerId, vehicle.ownerId) && Objects.equals(model, vehicle.model) && Objects.equals(seats, vehicle.seats) && Objects.equals(registrationDate, vehicle.registrationDate) && Objects.equals(licensePlate, vehicle.licensePlate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, ownerId, model, seats, registrationDate, licensePlate);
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

    public Vehicle withLicensePlate(final LicensePlate licensePlate) {
        return new Vehicle(this.id, this.ownerId, this.model, this.seats, this.registrationDate, licensePlate);
    }
}
