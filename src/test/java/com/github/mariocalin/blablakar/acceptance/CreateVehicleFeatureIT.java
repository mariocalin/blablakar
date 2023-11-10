package com.github.mariocalin.blablakar.acceptance;

import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static com.github.mariocalin.blablakar.utils.RestAssuredResponseAssert.assertThat;

@TestMethodOrder(OrderAnnotation.class)
class CreateVehicleFeatureIT extends AcceptanceTest {

    private final String licensePlate = "ES1234ART";

    @Test
    @DisplayName("A user creates a vehicle")
    @Order(1)
    void user_create_vehicle() {
        // Given:
        // Brand, Registration date, License Plate, Model and Seats for a vehicle
        final Map<String, Object> requestParameters = new HashMap<>();

        final var registrationDate = LocalDate.now();

        requestParameters.put("model", "Dacia Sandero");
        requestParameters.put("registrationDate", registrationDate);
        requestParameters.put("seats", 4);
        requestParameters.put("licensePlate", this.licensePlate);

        // When
        // A POST request with the parameters is sent to /v1/vehicle/
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/vehicle/");

        // Then
        // The code must be 201 - created
        // And the response must contain the id of the vehicle
        // And the ownerId
        // And the brand
        // And the model
        // And the seats
        assertThat(response).hasStatusCode(HttpStatus.CREATED).hasNonEmptyJsonPath("id")
                .hasJsonPathValue("ownerId", getCurrentUserId().value().getPlainValue()).hasJsonPathValue("model", "Dacia Sandero")
                .hasJsonPathIntegerValue("seats", 4).hasJsonPathValue("licensePlate", "ES1234ART")
                .hasJsonPathValue("registrationDate", registrationDate.toString());

        final var vehicleId = response.jsonPath().getString("id");

        final var vehicleResponse = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).get("/v1/vehicle/" + vehicleId);

        assertThat(vehicleResponse).hasStatusCode(HttpStatus.OK).hasSameBodyAs(response);
    }

    @Test
    @DisplayName("A user can not create a vehicle with an existing license")
    @Order(2)
    void create_vehicle_with_existing_license() {
        // Given:
        // Brand, Registration date, a duplicated license Plate and Model and Seats for a vehicle
        final Map<String, Object> requestParameters = new HashMap<>();

        final var registrationDate = LocalDate.now();

        requestParameters.put("model", "Dacia Logan");
        requestParameters.put("registrationDate", registrationDate);
        requestParameters.put("seats", 4);
        requestParameters.put("licensePlate", this.licensePlate);

        // When
        // A POST request with the parameters is sent to /v1/vehicle/
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/vehicle/");

        // Then
        // The code must be 400 - bad request
        // And the response must include the reason
        assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasJsonPathValue("reason", "License plate already exists");
    }

    @Test
    @DisplayName("A user can not create a vehicle without the required params")
    @Order(3)
    void cannot_create_vehicle_without_required_params() {
        // Given:
        // No parameters
        final Map<String, Object> requestParameters = new HashMap<>();

        // When
        // A POST request with the parameters is sent to /v1/vehicle/
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/vehicle/");

        // Then
        // The code must be 400 - bad request
        // And the response must include details of the error in each parameter
        assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasNonEmptyJsonPath("error.model").hasNonEmptyJsonPath("error.seats").hasNonEmptyJsonPath("error.licensePlate");
    }

    @Test
    @DisplayName("A user can create a vehicle without the optional params")
    @Order(4)
    void create_vehicle_without_optional_params() {
        // Given:
        // Brand, License Plate and Model and Seats for a vehicle
        final Map<String, Object> requestParameters = new HashMap<>();

        requestParameters.put("model", "Dacia Sandero");
        requestParameters.put("seats", 4);
        requestParameters.put("licensePlate", "ES1234CCD");

        // When
        // A POST request with the parameters is sent to /v1/vehicle/
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/vehicle/");


        // Then
        // The code must be 201 - created
        // And the response must contain the id of the vehicle
        // And the ownerId
        // And the brand
        // And the model
        // And the seats
        assertThat(response).hasStatusCode(HttpStatus.CREATED).hasNonEmptyJsonPath("id")
                .hasJsonPathValue("ownerId", getCurrentUserId().value().getPlainValue()).hasJsonPathValue("model", "Dacia Sandero")
                .hasJsonPathIntegerValue("seats", 4).hasJsonPathValue("licensePlate", "ES1234CCD").hasNonEmptyJsonPath("registrationDate");
    }
}
