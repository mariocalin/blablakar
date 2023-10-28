package com.github.mariocalin.blablakar.core.vehicle.domain;

import java.util.UUID;

import com.github.mariocalin.blablakar.core.shared.IdProvider;
import com.github.mariocalin.blablakar.core.shared.Identifier;
import org.springframework.lang.NonNull;

public class VehicleId extends Identifier {

  public VehicleId(final UUID value) {
    super(value);
  }

  public static VehicleId from(@NonNull final String vehicleId) {
    return new VehicleId(IdProvider.from(vehicleId));
  }
}
