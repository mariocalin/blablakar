package com.github.mariocalin.blablakar.core.trip.infrastructure.web.v1;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping(value = "/v1/trip", produces = "application/json")
public interface TripEndpoint {

    @PostMapping(value = "/", consumes = "application/json", produces = "application/json")
    ResponseEntity<TripResource> createTrip(@Valid @RequestBody CreateTripRequest request);

}
