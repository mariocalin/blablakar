package com.github.mariocalin.blablakar.core.vehicle.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FindVehicleByIdAndOwnerIdQueryHandler implements QueryHandler<Optional<Vehicle>, FindVehicleByIdAndOwnerIdQuery> {

    private final VehicleRepository vehicleRepository;

    public FindVehicleByIdAndOwnerIdQueryHandler(final VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public Optional<Vehicle> handle(final FindVehicleByIdAndOwnerIdQuery query) {
        return this.vehicleRepository.find(query.vehicleId()).filter(vehicle -> vehicle.ownerId().equals(query.ownerId()));
    }
}
