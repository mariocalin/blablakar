package com.github.mariocalin.blablakar.core.vehicle.domain;

import java.util.Objects;

import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

public class VehicleSeats extends ValueObject<Integer> {

  private VehicleSeats(final Integer value) {
    super(value);
  }

  public static VehicleSeats from(@NonNull final Integer value) {
    Objects.requireNonNull(value, "VehicleSeats value cannot be null");
    
    if (value < 0) {
      throw new IllegalArgumentException("Seats value must be greater than 0");
    }

    return new VehicleSeats(value);
  }

}