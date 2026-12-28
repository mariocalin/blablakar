package com.github.mariocalin.blablakar.acceptance.steps;

import io.restassured.response.Response;

/** State shared by the step classes. Cucumber creates a new one for each scenario. */
public class ScenarioState {
  /** Response to the last action of the user, the one that the "Then" steps check. */
  Response response;

  String userId;
  String userEmail;
  String vehicleId;
  String tripId;
  String tripName;
}
