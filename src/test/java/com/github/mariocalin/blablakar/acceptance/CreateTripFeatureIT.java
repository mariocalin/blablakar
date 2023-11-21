package com.github.mariocalin.blablakar.acceptance;

import com.github.mariocalin.blablakar.core.shared.Identifier;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleModel;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleSeats;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static com.github.mariocalin.blablakar.core.vehicle.domain.LicensePlateMother.randomLicensePlate;
import static com.github.mariocalin.blablakar.utils.RestAssuredResponseAssert.assertThat;

class CreateTripFeatureIT extends AcceptanceTest {

    private final VehicleSeats vehicleSeats = new VehicleSeats(4);
    private VehicleId vehicleId;

    @BeforeAll
    void createVehicle() {
        final Map<String, Object> requestParameters = new HashMap<>();
        requestParameters.put("model", new VehicleModel("Dacia Sandero").value());
        requestParameters.put("seats", this.vehicleSeats.value());
        requestParameters.put("licensePlate", randomLicensePlate().value());

        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/vehicle/");

        final var vehicleId = response.jsonPath().getString("id");
        this.vehicleId = VehicleId.from(vehicleId);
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

        requestParameters.put("vehicleId", this.vehicleId.value().getPlainValue());
        requestParameters.put("name", tripName);
        requestParameters.put("date", date);
        requestParameters.put("origin", originLocation);
        requestParameters.put("destination", destinationLocation);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        final var tripId = response.jsonPath().getString("id");

        assertThat(response).hasStatusCode(HttpStatus.CREATED).hasHeaderWithValue("location", "/v1/trip/" + tripId)
                .hasNonEmptyJsonPath("id").hasJsonPathValue("name", tripName).hasJsonPathValue("date", date.toString())
                .hasJsonPathValue("origin.latitude", originLocation.get("latitude").toString())
                .hasJsonPathValue("origin.longitude", originLocation.get("longitude").toString())
                .hasJsonPathValue("destination.latitude", destinationLocation.get("latitude").toString())
                .hasJsonPathValue("destination.longitude", destinationLocation.get("longitude").toString())
                .hasJsonPathIntegerValue("seats", this.vehicleSeats.value())
                .hasJsonPathValue("vehicleId", this.vehicleId.value().getPlainValue());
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

        assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasNonEmptyJsonPath("error.vehicle.id");
    }

    @Test
    @DisplayName("A user cannot create a trip with non existing vehicle")
    void user_cannot_create_trip_with_vehicle_that_does_not_exist() {
        // Given
        final Map<String, Object> requestParameters = new HashMap<>();
        final var date = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

        final var tripName = "Trip from Murcia to Madrid";
        final var originLocation = Map.of("latitude", 38.00527885676373, "longitude", -1.157313236690662);
        final var destinationLocation = Map.of("latitude", 40.419432615358836, "longitude", -3.692635771316359);

        requestParameters.put("vehicleId", Identifier.provide().getPlainValue());
        requestParameters.put("name", tripName);
        requestParameters.put("date", date);
        requestParameters.put("origin", originLocation);
        requestParameters.put("destination", destinationLocation);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasJsonPathValue("reason", "The user is not the owner of the vehicle");
    }

    @Test
    @DisplayName("A user cannot create a trip without origin or destination")
    void user_cannot_create_trip_without_origin_or_destination() {
        // Given
        final Map<String, Object> requestParameters = new HashMap<>();
        final var date = LocalDateTime.of(2023, 1, 1, 10, 0, 0);

        final var tripName = "Trip from Murcia to Madrid";

        requestParameters.put("vehicleId", this.vehicleId.value().getPlainValue());
        requestParameters.put("name", tripName);
        requestParameters.put("date", date);

        // When
        final var response = getCurrentUserRequestAuthorization().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/trip/");

        // Then
        assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasJsonPathValue("type", "WRONG_PARAMETERS")
                .hasNonEmptyJsonPath("error.origin").hasNonEmptyJsonPath("error.destination");
    }

}
