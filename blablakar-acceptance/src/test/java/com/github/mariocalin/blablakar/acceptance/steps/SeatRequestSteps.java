package com.github.mariocalin.blablakar.acceptance.steps;

import com.github.mariocalin.blablakar.acceptance.api.BlablakarApi;
import com.github.mariocalin.blablakar.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.acceptance.utils.RestAssuredResponseAssert;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import java.util.UUID;
import org.apache.commons.lang3.RandomStringUtils;

public class SeatRequestSteps {
  private static final String PASSWORD = "12345ABCDE";

  private final BlablakarApi api;
  private final ScenarioState state;

  public SeatRequestSteps(final BlablakarApi api, final ScenarioState state) {
    this.api = api;
    this.state = state;
  }

  @Given("another user has requested a seat in the trip")
  public void anotherUserHasRequestedSeat() {
    requestSeatAsAnotherUser();
    seatIsRequested();
  }

  @When("another user requests a seat in the trip")
  public void requestSeatAsAnotherUser() {
    logInAsAnotherUser();
    requestSeat();
  }

  @When("the user requests a seat in the trip")
  @When("that user requests a seat in the trip again")
  public void requestSeat() {
    state.response = api.requestSeat(state.tripId);
  }

  @When("the user requests a seat in a trip that does not exist")
  public void requestSeatInUnknownTrip() {
    state.response = api.requestSeat(UUID.randomUUID().toString());
  }

  @Then("the seat is requested")
  public void seatIsRequested() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.CREATED)
        .hasJsonPathValue("tripId", state.tripId)
        .hasJsonPathValue("status", "REQUESTED");
  }

  @Then("the trip is not found")
  public void tripIsNotFound() {
    RestAssuredResponseAssert.assertThat(state.response)
        .hasStatusCode(HttpStatus.NOT_FOUND)
        .hasJsonPathValue("type", "NOT_FOUND");
  }

  private void logInAsAnotherUser() {
    final String username = RandomStringUtils.insecure().nextAlphabetic(12);
    final String email = username + "@mail.com";
    final var registration =
        api.registerUser(Map.of("username", username, "email", email, "password", PASSWORD));
    RestAssuredResponseAssert.assertThat(registration).hasStatusCode(HttpStatus.CREATED);
    api.authenticateWith(api.logIn(email, PASSWORD).jsonPath().getString("access_token"));
  }
}
