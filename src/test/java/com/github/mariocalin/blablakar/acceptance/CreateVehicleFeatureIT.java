package com.github.mariocalin.blablakar.acceptance;

import static com.github.mariocalin.blablakar.utils.RestAssuredResponseAssert.assertThat;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.http.HttpStatus;

@TestMethodOrder(OrderAnnotation.class)
class CreateVehicleFeatureIT extends AcceptanceTest {

  private final String licensePlate = "ES1234ART";

  @Test
  @DisplayName("A user creates a vehicle")
  @Order(1)
  void user_create_vehicle() {
    // Given:
    // Brand, License Plate and Model and Seats for a vehicle
    final Map<String, Object> requestParameters = new HashMap<>();

    final var registrationDate = LocalDate.now();

    requestParameters.put("model", "Dacia Sandero");
    requestParameters.put("registrationDate", registrationDate);
    requestParameters.put("seats", 5);
    requestParameters.put("licensePlate", this.licensePlate);

    // When
    // A POST request with the parameters is sent to /v1/vehicle/
    final var response =
        getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when().contentType(ContentType.JSON)
            .post("/v1/vehicle/");

    // Then
    // The code must be 201 - created
    // And the response must contain the id of the vehicle
    // And the ownerId
    // And the brand
    // And the model
    // And the seats
    assertThat(response).hasStatusCode(HttpStatus.CREATED).hasNonEmptyJsonPath("id")
        .hasJsonPathValue("ownerId", getCurrentUserId().getPlainValue()).hasJsonPathValue("model", "Dacia Sandero")
        .hasJsonPathIntegerValue("seats", 5).hasJsonPathValue("licensePlate", "ES1234ART")
        .hasJsonPathValue("registrationDate", registrationDate.toString());

    final var vehicleId = response.jsonPath().getString("id");

    final var vehicleResponse = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).get("/v1/vehicle/" + vehicleId);
    assertThat(vehicleResponse).hasStatusCode(HttpStatus.OK).hasSameBodyAs(response);
  }
}
