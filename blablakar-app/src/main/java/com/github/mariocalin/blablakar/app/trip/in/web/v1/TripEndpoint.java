package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import com.github.mariocalin.blablakar.app.shared.validation.ValidIdentifier;
import com.github.mariocalin.blablakar.app.shared.web.ApiErrorResponses;
import com.github.mariocalin.blablakar.app.shared.web.NotFoundResponse;
import com.github.mariocalin.blablakar.app.shared.web.UnauthorizedResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@Tag(name = "Trips")
@ApiErrorResponses
@UnauthorizedResponse
@RequestMapping(value = "/api/v1/trip", produces = "application/json")
public interface TripEndpoint {

  @ApiResponse(responseCode = "201", description = "Created")
  @PostMapping(value = "/", consumes = "application/json", produces = "application/json")
  ResponseEntity<TripResource> createTrip(@Valid @RequestBody CreateTripRequest request);

  @ApiResponse(responseCode = "201", description = "Created")
  @NotFoundResponse
  @PostMapping(value = "/{tripId}/seat-request", produces = "application/json")
  ResponseEntity<SeatRequestResource> requestSeat(
      @PathVariable("tripId") @ValidIdentifier @Schema(format = "uuid") String tripId);
}
