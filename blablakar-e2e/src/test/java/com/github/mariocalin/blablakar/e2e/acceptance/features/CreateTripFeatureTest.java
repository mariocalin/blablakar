package com.github.mariocalin.blablakar.e2e.acceptance.features;

import com.github.mariocalin.blablakar.e2e.acceptance.Model;
import com.github.mariocalin.blablakar.e2e.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.e2e.acceptance.utils.RestAssuredResponseAssert;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

class CreateTripFeatureTest extends FeatureTest {

    private final Integer vehicleSeats = 4;
    private String vehicleId;

    @BeforeAll
    void createVehicle() {
        final Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put("model", "Dacia Sandero");
        requestParameters.put("seats", this.vehicleSeats);
        requestParameters.put("licensePlate", Model.randomLicensePlate());

        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/vehicle/");

        this.vehicleId = response.jsonPath().getString("id");
    }

    @Test
    @DisplayName("A user with one vehicle creates a trip")
    void user_vehicle_creates_trip() {
        // Given
        final Map<String, Object> requestParameters = new HashMap<>();
        final var date = LocalDateTime.now().plusDays(1);

        final var tripName = "Trip from Murcia to Madrid";
        final var originLocation = Map.of("latitude", 38.00527885676373, "longitude", -1.157313236690662);
        final var destinationLocation = Map.of("latitude", 40.419432615358836, "longitude", -3.692635771316359);

        requestParameters.put("vehicleId", this.vehicleId);
        requestParameters.put("name", tripName);
        requestParameters.put("date", date);
        requestParameters.put("origin", originLocation);
        requestParameters.put("destination", destinationLocation);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        final var tripId = response.jsonPath().getString("id");

        RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.CREATED)
                .hasHeaderWithValue("location", "/v1/trip/" + tripId).hasNonEmptyJsonPath("id").hasJsonPathValue("name", tripName)
                .hasJsonPathDateValue("date", date).hasJsonPathDoubleValue("origin.latitude", originLocation.get("latitude"))
                .hasJsonPathDoubleValue("origin.longitude", originLocation.get("longitude"))
                .hasJsonPathDoubleValue("destination.latitude", destinationLocation.get("latitude"))
                .hasJsonPathDoubleValue("destination.longitude", destinationLocation.get("longitude"))
                .hasJsonPathIntegerValue("seats", this.vehicleSeats).hasJsonPathValue("vehicleId", this.vehicleId);
    }

    @Test
    @DisplayName("A user cannot create a trip with no vehicle")
    void user_cannot_create_trip_with_no_vehicle() {
        // Given
        final Map<String, Object> requestParameters = new HashMap<>();
        final var date = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

        final var tripName = "Trip from Murcia to Madrid";
        final var originLocation = Map.of("latitude", 38.00527885676373, "longitude", -1.157313236690662);
        final var destinationLocation = Map.of("latitude", 40.419432615358836, "longitude", -3.692635771316359);

        requestParameters.put("name", tripName);
        requestParameters.put("date", date);
        requestParameters.put("origin", originLocation);
        requestParameters.put("destination", destinationLocation);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasNonEmptyJsonPath("error.vehicleId");
    }

    @Test
    @DisplayName("A user cannot create a trip with non existing vehicle")
    void user_cannot_create_trip_with_vehicle_that_does_not_exist() {
        // Given
        final Map<String, Object> requestParameters = new HashMap<>();
        final var date = LocalDateTime.now().plusDays(1);

        final var tripName = "Trip from Murcia to Madrid";
        final var originLocation = Map.of("latitude", 38.00527885676373, "longitude", -1.157313236690662);
        final var destinationLocation = Map.of("latitude", 40.419432615358836, "longitude", -3.692635771316359);

        requestParameters.put("vehicleId", UUID.randomUUID().toString());
        requestParameters.put("name", tripName);
        requestParameters.put("date", date);
        requestParameters.put("origin", originLocation);
        requestParameters.put("destination", destinationLocation);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasJsonPathValue("reason", "The user is not the owner of the vehicle");
    }

    @Test
    @DisplayName("A user cannot create a trip without origin or destination")
    void user_cannot_create_trip_without_origin_or_destination() {
        // Given
        final Map<String, Object> requestParameters = new HashMap<>();
        final var date = LocalDateTime.now().plusDays(1);

        final var tripName = "Trip from Murcia to Madrid";

        requestParameters.put("vehicleId", this.vehicleId);
        requestParameters.put("name", tripName);
        requestParameters.put("date", date);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasNonEmptyJsonPath("error.origin").hasNonEmptyJsonPath("error.destination");
    }

}
