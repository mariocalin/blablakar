package com.github.mariocalin.blablakar.acceptance.api;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/** HTTP client of Mailpit, the email server that receives what the application sends. */
public class MailpitApi {
  private static final String BASE_URL = System.getProperty("mailpit.url", "http://localhost:8026");

  public Response findEmailsTo(final String email) {
    return request().queryParam("query", "to:\"" + email + "\"").get("/api/v1/search");
  }

  /** The search only gives a summary. This also gives the text. */
  public Response findEmail(final String emailId) {
    return request().get("/api/v1/message/{emailId}", emailId);
  }

  private static RequestSpecification request() {
    return RestAssured.given().baseUri(BASE_URL);
  }
}
