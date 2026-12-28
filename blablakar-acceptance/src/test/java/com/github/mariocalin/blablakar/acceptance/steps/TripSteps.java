package com.github.mariocalin.blablakar.acceptance.steps;

import com.github.mariocalin.blablakar.acceptance.api.BlablakarApi;
import com.github.mariocalin.blablakar.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.acceptance.utils.RestAssuredResponseAssert;
import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class TripSteps {
  /** With an accent, to check that it arrives well in the emails. */
  private static final String TRIP_NAME = "Weekend in Málaga";

  private final BlablakarApi api;
  private final ScenarioState state;

  private final OffsetDateTime tomorrow = OffsetDateTime.now(ZoneOffset.UTC).plusDays(1);
  private City origin;
  private City destination;

  public TripSteps(final BlablakarApi api, final ScenarioState state) {
    this.api = api;
    this.state = state;
  }

  @ParameterType("Murcia|Madrid")
  public City city(final String name) {
    return City.valueOf(name.toUpperCase(Locale.ROOT));
  }

  @When("the user creates a trip from {city} to {city} for tomorrow")
  public void createTrip(final City from, final City to) {
    this.origin = from;
    this.destination = to;
    createTripWithVehicle(state.vehicleId);
  }

  @When("the user creates a trip from {city} to {city} for tomorrow with {int} seats")
  public void createTripWithSeats(final City from, final City to, final int seats) {
    this.origin = from;
    this.destination = to;
    state.response = api.createTrip(tripWith(state.vehicleId, Map.of("seats", seats)));
  }

  @Given("the user has a trip with {int} seat(s)")
  public void userHasTripWithSeats(final int seats) {
    createTripWithSeats(City.MURCIA, City.MADRID, seats);
    tripIsCreated();
    state.tripId = state.response.jsonPath().getString("id");
    state.tripName = TRIP_NAME;
  }

  @When("the user creates a trip with a vehicle that does not exist")
  public void createTripWithUnknownVehicle() {
    this.origin = City.MURCIA;
    this.destination = City.MADRID;
    createTripWithVehicle(UUID.randomUUID().toString());
  }

  @When("the user creates a trip from {city} to the latitude {int} and the longitude {int}")
  public void createTripToCoordinates(final City from, final int latitude, final int longitude) {
    this.origin = from;
    this.destination = City.MADRID;
    final var coordinates = Map.of("latitude", latitude, "longitude", longitude);
    state.response = api.createTrip(tripWith(state.vehicleId, Map.of("destination", coordinates)));
  }

  @When("the user creates a trip from {city} to {city} in the year {int}")
  public void createTripInYear(final City from, final City to, final int year) {
    this.origin = from;
    this.destination = to;
    final String date = tomorrow.withDayOfYear(1).withYear(year).toString();
    state.response = api.createTrip(tripWith(state.vehicleId, Map.of("date", date)));
  }

  @When("the user creates a trip from {city} to {city} with a blank name")
  public void createTripWithBlankName(final City from, final City to) {
    this.origin = from;
    this.destination = to;
    state.response = api.createTrip(tripWith(state.vehicleId, Map.of("name", "   ")));
  }

  @Then("the destination is rejected")
  public void destinationIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.'destination.latitude'");
  }

  @Then("the trip date is rejected")
  public void tripDateIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.date");
  }

  @Then("the trip name is rejected")
  public void tripNameIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.name");
  }

  @Then("the trip is created")
  public void tripIsCreated() {
    final var tripId = state.response.jsonPath().getString("id");

    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.CREATED)
        .hasNonEmptyJsonPath("id")
        .hasHeaderWithValue("location", "/api/v1/trip/" + tripId)
        .hasJsonPathValue("name", TRIP_NAME)
        .hasJsonPathValue("vehicleId", state.vehicleId)
        .hasJsonPathDateValue("date", tomorrow)
        .hasJsonPathDoubleValue("origin.latitude", origin.latitude)
        .hasJsonPathDoubleValue("origin.longitude", origin.longitude)
        .hasJsonPathDoubleValue("destination.latitude", destination.latitude)
        .hasJsonPathDoubleValue("destination.longitude", destination.longitude);
  }

  @Then("the trip is pending")
  public void tripIsPending() {
    RestAssuredResponseAssert.assertThat(state.response).hasJsonPathValue("status", "PENDING");
  }

  @Then("the trip has {int} available seats")
  public void tripHasAvailableSeats(final int seats) {
    RestAssuredResponseAssert.assertThat(state.response).hasJsonPathIntegerValue("seats", seats);
  }

  private void createTripWithVehicle(final String vehicleId) {
    state.response = api.createTrip(tripWith(vehicleId, Map.of()));
  }

  private Map<String, Object> tripWith(
      final String vehicleId, final Map<String, Object> otherFields) {
    final Map<String, Object> trip =
        new HashMap<>(
            Map.of(
                "vehicleId", vehicleId,
                "name", TRIP_NAME,
                "date", tomorrow.toString(),
                "origin", origin.toLocation(),
                "destination", destination.toLocation()));
    trip.putAll(otherFields);
    return trip;
  }

  public enum City {
    MURCIA(38.00527885676373, -1.157313236690662),
    MADRID(40.419432615358836, -3.692635771316359);

    private final double latitude;
    private final double longitude;

    City(final double latitude, final double longitude) {
      this.latitude = latitude;
      this.longitude = longitude;
    }

    private Map<String, Double> toLocation() {
      return Map.of("latitude", latitude, "longitude", longitude);
    }
  }
}
