package com.github.mariocalin.blablakar.acceptance.api;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Map;

/** HTTP client of the API. It sends the token in every request once there is one. */
public class BlablakarApi {
  private static final String BASE_URL =
      System.getProperty("blablakar.url", "http://localhost:9090");

  private String token;

  public void authenticateWith(final String newToken) {
    this.token = newToken;
  }

  public Response registerUser(final Map<String, Object> body) {
    return request().body(body).post("/api/v1/user/register");
  }

  public Response logIn(final String email, final String password) {
    return request().auth().preemptive().basic(email, password).post("/api/token");
  }

  public Response createVehicle(final Map<String, Object> body) {
    return request().body(body).post("/api/v1/vehicle/");
  }

  public Response findVehicle(final String vehicleId) {
    return request().get("/api/v1/vehicle/{vehicleId}", vehicleId);
  }

  public Response createTrip(final Map<String, Object> body) {
    return request().body(body).post("/api/v1/trip/");
  }

  public Response requestSeat(final String tripId) {
    return request().post("/api/v1/trip/{tripId}/seat-request", tripId);
  }

  private RequestSpecification request() {
    final var request = RestAssured.given().baseUri(BASE_URL).contentType(ContentType.JSON);
    return token == null ? request : request.header("Authorization", "Bearer " + token);
  }
}
