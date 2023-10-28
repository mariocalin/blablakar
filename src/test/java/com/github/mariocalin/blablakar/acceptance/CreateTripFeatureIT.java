package com.github.mariocalin.blablakar.acceptance;

import java.util.Map;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreateTripFeatureIT extends AcceptanceTest {

  @Test
  @DisplayName("A user with at least one vehicle creates a trip")
  void user_vehicle_creates_trip() {
    // Given
    // A user with a registered vehicle, a trip name, origin and destination location
    final Map<String, Object> requestParameters = Map.of();

    // When
    // A POST request with the parameters is sent to /v1/trip/
    final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON)
        .body(requestParameters).when().contentType(ContentType.JSON).post("/v1/vehicle/");

    // Then

  }

}
