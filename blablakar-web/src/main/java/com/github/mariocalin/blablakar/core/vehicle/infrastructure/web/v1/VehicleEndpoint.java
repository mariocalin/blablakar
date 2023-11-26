package com.github.mariocalin.blablakar.core.vehicle.infrastructure.web.v1;

import com.github.mariocalin.blablakar.core.shared.validation.ValidIdentifier;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping(value = "/v1/vehicle", produces = "application/json")
public interface VehicleEndpoint {

    @PostMapping(value = "/", consumes = "application/json", produces = "application/json")
    ResponseEntity<VehicleResource> createVehicle(@Valid @RequestBody CreateVehicleRequest request);

    @GetMapping(value = "/{vehicleId}", produces = "application/json")
    ResponseEntity<VehicleResource> findVehicleById(@PathVariable("vehicleId") @ValidIdentifier String vehicleId);

}
