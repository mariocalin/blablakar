package com.github.mariocalin.blablakar.acceptance.steps;

import com.github.mariocalin.blablakar.acceptance.Model;
import com.github.mariocalin.blablakar.acceptance.api.BlablakarApi;
import com.github.mariocalin.blablakar.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.acceptance.utils.RestAssuredResponseAssert;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class VehicleSteps {
  private final BlablakarApi api;
  private final ScenarioState state;

  private final Map<String, Object> vehicle =
      new HashMap<>(
          Map.of(
              "model",
              "Dacia Sandero",
              "seats",
              4,
              "licensePlate",
              Model.randomLicensePlate(),
              "registrationDate",
              LocalDate.now(ZoneOffset.UTC).toString()));

  public VehicleSteps(final BlablakarApi api, final ScenarioState state) {
    this.api = api;
    this.state = state;
  }

  @Given("the user has a vehicle")
  public void userHasVehicle() {
    createVehicle();
    vehicleIsCreated();
    state.vehicleId = state.response.jsonPath().getString("id");
  }

  @Given("the user has a vehicle with {int} seats")
  public void userHasVehicleWithSeats(final int seats) {
    vehicle.put("seats", seats);
    userHasVehicle();
  }

  @When("the user creates a vehicle")
  public void createVehicle() {
    state.response = api.createVehicle(vehicle);
  }

  @When("the user creates a vehicle without a registration date")
  public void createVehicleWithoutRegistrationDate() {
    vehicle.remove("registrationDate");
    createVehicle();
  }

  @When("the user creates another vehicle with the same license plate")
  public void createVehicleWithSameLicensePlate() {
    vehicle.put("model", "Dacia Logan");
    createVehicle();
  }

  @When("the user creates a vehicle with the license plate {string}")
  public void createVehicleWithLicensePlate(final String licensePlate) {
    vehicle.put("licensePlate", licensePlate);
    createVehicle();
  }

  @When("the user creates a vehicle with a model of {int} characters")
  public void createVehicleWithModelOfLength(final int length) {
    vehicle.put("model", "a".repeat(length));
    createVehicle();
  }

  @When("the user creates a vehicle registered in the year {int}")
  public void createVehicleRegisteredInYear(final int year) {
    vehicle.put("registrationDate", LocalDate.of(year, 1, 1).toString());
    createVehicle();
  }

  @When("the user creates a vehicle registered tomorrow")
  public void createVehicleRegisteredTomorrow() {
    vehicle.put("registrationDate", LocalDate.now(ZoneOffset.UTC).plusDays(1).toString());
    createVehicle();
  }

  @When("the user looks up a vehicle that does not exist")
  public void lookUpUnknownVehicle() {
    state.response = api.findVehicle(UUID.randomUUID().toString());
  }

  @Then("the vehicle is not found")
  public void vehicleIsNotFound() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.NOT_FOUND)
        .hasJsonPathValue("type", "NOT_FOUND");
  }

  @Then("the registration date is rejected")
  public void registrationDateIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.registrationDate");
  }

  @Then("the model is rejected")
  public void modelIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.model");
  }

  @Then("the license plate is rejected")
  public void licensePlateIsRejected() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.BAD_REQUEST)
        .hasNonEmptyJsonPath("error.licensePlate");
  }

  @Then("the vehicle is created")
  public void vehicleIsCreated() {
    final var response =
        RestAssuredResponseAssert.assertThat(state.response)
            .hasStatusCode(HttpStatus.CREATED)
            .hasNonEmptyJsonPath("id");
    vehicle.forEach((field, value) -> response.hasJsonPathValue(field, value.toString()));
  }

  @Then("the user is the owner of the vehicle")
  public void userIsOwner() {
    RestAssuredResponseAssert.assertThat(state.response).hasJsonPathValue("ownerId", state.userId);
  }

  @Then("the vehicle has a registration date")
  public void vehicleHasRegistrationDate() {
    RestAssuredResponseAssert.assertThat(state.response).hasNonEmptyJsonPath("registrationDate");
  }

  @Then("the user can look up the vehicle")
  public void userCanLookUpVehicle() {
    final var vehicleId = state.response.jsonPath().getString("id");

    RestAssuredResponseAssert.assertThat(api.findVehicle(vehicleId))
        .hasStatusCode(HttpStatus.OK)
        .hasSameBodyAs(state.response);
  }
}
