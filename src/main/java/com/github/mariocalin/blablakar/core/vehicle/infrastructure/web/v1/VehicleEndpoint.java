package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping(value = "/v1/vehicle", produces = "application/json")
public interface VehicleEndpoint {

  @PostMapping(value = "/", consumes = "application/json", produces = "application/json")
  ResponseEntity<VehicleResource> createVehicle(@Valid @RequestBody CreateVehicleRequest request);

  @GetMapping(value = "/{vehicleId}", produces = "application/json")
  ResponseEntity<VehicleResource> findVehicleById(@Valid @PathVariable("vehicleId") String vehicleId);

}
