package com.github.mariocalin.blablakar.app.vehicle.in.web.v1;

import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleResourceMapper {

  public VehicleResource mapToResource(final Vehicle vehicle) {
    return new VehicleResource(
        vehicle.id().value().toString(),
        vehicle.ownerId().value().toString(),
        vehicle.model().value(),
        vehicle.seats().value(),
        vehicle.registrationDate().value(),
        vehicle.licensePlate().value());
  }
}
