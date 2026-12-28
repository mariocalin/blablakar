package com.github.mariocalin.blablakar.core.vehicle.application.query;

import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import com.github.mariocalin.blablakar.core.vehicle.application.VehicleRepository;
import java.util.Optional;

public class FindVehicleSeatsByIdAndOwnerIdQueryHandler
    implements QueryHandler<Optional<Integer>, FindVehicleSeatsByIdAndOwnerIdQuery> {

  private final VehicleRepository vehicleRepository;

  public FindVehicleSeatsByIdAndOwnerIdQueryHandler(final VehicleRepository vehicleRepository) {
    this.vehicleRepository = vehicleRepository;
  }

  @Override
  public Optional<Integer> handle(final FindVehicleSeatsByIdAndOwnerIdQuery query) {
    return this.vehicleRepository
        .find(query.vehicleId())
        .filter(vehicle -> vehicle.ownerId().equals(query.ownerId()))
        .map(vehicle -> vehicle.seats().value());
  }
}
