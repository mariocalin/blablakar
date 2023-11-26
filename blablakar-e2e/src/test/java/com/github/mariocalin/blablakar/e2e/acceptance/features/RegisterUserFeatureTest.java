package com.github.mariocalin.blablakar.e2e.acceptance.features;

import com.github.mariocalin.blablakar.e2e.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.e2e.acceptance.utils.RestAssuredResponseAssert;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

class RegisterUserFeatureTest extends FeatureTest {

    private static final Logger log = LoggerFactory.getLogger(RegisterUserFeatureTest.class);

    @Test
    @DisplayName("Register user with username, email and secure password")
    void register_user_with_parameters() {
        // Given:
        // A no existing username, no existing email and secure password
        final var username = RandomStringUtils.randomAlphabetic(8);
        final var email = RandomStringUtils.randomAlphabetic(10) + "@mail.com";
        final var password = RandomStringUtils.randomAlphabetic(12);
        final var requestParameters = Map.of("userName", username, "email", email, "password", password);

        // When:
        // A request with the parameters is sent to /v1/user/register
        final var response = RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/v1/user/register");

        // Then:
        // The response must contain the userName, email, userId and no password
        RestAssuredResponseAssert.assertThat(response)
                .hasJsonPathValue("userName", username)
                .hasJsonPathValue("email", email)
                .hasNonEmptyJsonPath("userId")
                .jsonPathNotPresent("password")
                // And:
                // The code must be 201
                .hasStatusCode(HttpStatus.CREATED)
                // And:
                // The header location must be present with a link to user info
                .hasHeaderWithValue("location", "/v1/user");
    }

    @Test
    @DisplayName("Will not register user with missing parameters")
    void register_user_without_required_parameters() {
        final var username = RandomStringUtils.randomAlphabetic(8);
        final var email = RandomStringUtils.randomAlphabetic(10) + "@mail.com";
        final var password = RandomStringUtils.randomAlphabetic(12);

        // Given:
        // Register user requests with missing parameters
        final var requestParametersWithoutUsername = Map.of("email", email, "password", password);
        final var requestParametersWithoutEmail = Map.of("userName", username, "password", password);
        final var requestParametersWithoutPassword = Map.of("userName", username, "email", email);

        // When:
        // Each request is sent individually to /v1/user/register
        final var responseWithoutUsername = RestAssured.given().request().contentType(ContentType.JSON)
                .body(requestParametersWithoutUsername).when().contentType(ContentType.JSON).post("/v1/user/register");
        final var responseWithoutEmail = RestAssured.given().request().contentType(ContentType.JSON)
                .body(requestParametersWithoutEmail).when().contentType(ContentType.JSON).post("/v1/user/register");
        final var responseWithoutPassword = RestAssured.given().request().contentType(ContentType.JSON)
                .body(requestParametersWithoutPassword).when().contentType(ContentType.JSON).post("/v1/user/register");

        // Then:
        // The code must be 400 for all responses
        RestAssuredResponseAssert.assertThat(responseWithoutUsername).hasStatusCode(HttpStatus.BAD_REQUEST);
        RestAssuredResponseAssert.assertThat(responseWithoutEmail).hasStatusCode(HttpStatus.BAD_REQUEST);
        RestAssuredResponseAssert.assertThat(responseWithoutPassword).hasStatusCode(HttpStatus.BAD_REQUEST);

        // And:
        // Each response must contain a timestamp
        RestAssuredResponseAssert.assertThat(responseWithoutUsername).hasNonEmptyJsonPath("timestamp");
        RestAssuredResponseAssert.assertThat(responseWithoutEmail).hasNonEmptyJsonPath("timestamp");
        RestAssuredResponseAssert.assertThat(responseWithoutPassword).hasNonEmptyJsonPath("timestamp");

        // And:
        // Each response must contain an error type called WRONG_PARAMETERS
        RestAssuredResponseAssert.assertThat(responseWithoutUsername).hasJsonPathValue("type", "WRONG_PARAMETERS");
        RestAssuredResponseAssert.assertThat(responseWithoutEmail).hasJsonPathValue("type", "WRONG_PARAMETERS");
        RestAssuredResponseAssert.assertThat(responseWithoutPassword).hasJsonPathValue("type", "WRONG_PARAMETERS");

        // And:
        // Each response must contain an error message indicating the missing parameter
        RestAssuredResponseAssert.assertThat(responseWithoutUsername).hasNonEmptyJsonPath("error.userName");
        RestAssuredResponseAssert.assertThat(responseWithoutEmail).hasNonEmptyJsonPath("error.email");
        RestAssuredResponseAssert.assertThat(responseWithoutPassword).hasNonEmptyJsonPath("error.password");
    }

}
