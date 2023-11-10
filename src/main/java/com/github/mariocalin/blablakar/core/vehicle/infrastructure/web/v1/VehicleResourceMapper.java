package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleResourceMapper {

    public VehicleResource mapToResource(final Vehicle vehicle) {
        return new VehicleResource(vehicle.getId().value().getPlainValue(), vehicle.getOwnerId().value().getPlainValue(),
                vehicle.getModel().value(), vehicle.getSeats().value(), vehicle.getRegistrationDate().value(),
                vehicle.getLicensePlate().value());
    }
}
