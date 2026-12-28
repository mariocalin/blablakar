package com.github.mariocalin.blablakar.app.vehicle.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.validation.ValidIdentifier;
import com.github.mariocalin.blablakar.app.shared.web.ApiErrorResponses;
import com.github.mariocalin.blablakar.app.shared.web.NotFoundResponse;
import com.github.mariocalin.blablakar.app.shared.web.UnauthorizedResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Vehicles")
@ApiErrorResponses
@UnauthorizedResponse
@RequestMapping(value = "/api/v1/vehicle", produces = "application/json")
public interface VehicleEndpoint {

  @ApiResponse(responseCode = "201", description = "Created")
  @PostMapping(value = "/", consumes = "application/json", produces = "application/json")
  ResponseEntity<VehicleResource> createVehicle(@Valid @RequestBody CreateVehicleRequest request);

  @ApiResponse(responseCode = "200", description = "Found")
  @NotFoundResponse
  @GetMapping(value = "/{vehicleId}", produces = "application/json")
  ResponseEntity<VehicleResource> findVehicleById(
      @PathVariable("vehicleId") @ValidIdentifier @Schema(format = "uuid") String vehicleId);
}
