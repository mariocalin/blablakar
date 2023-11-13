package com.github.mariocalin.blablakar.core.vehicle.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import com.github.mariocalin.blablakar.core.vehicle.domain.Vehicle;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class FindVehicleByIdQueryHandler implements QueryHandler<Optional<Vehicle>, FindVehicleByIdQuery> {

    private final VehicleRepository vehicleRepository;

    public FindVehicleByIdQueryHandler(final VehicleRepository vehicleRepository) {
        this.vehicleRepository = vehicleRepository;
    }

    @Override
    public Optional<Vehicle> handle(final FindVehicleByIdQuery query) {
        return this.vehicleRepository.find(query.vehicleId());
    }
}
