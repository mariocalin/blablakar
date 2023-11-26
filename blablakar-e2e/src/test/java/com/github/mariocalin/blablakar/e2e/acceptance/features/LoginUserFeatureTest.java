package com.github.mariocalin.blablakar.e2e.acceptance.features;

import com.github.mariocalin.blablakar.e2e.acceptance.config.AcceptanceFixtures;
import com.github.mariocalin.blablakar.e2e.acceptance.utils.HttpStatus;
import com.github.mariocalin.blablakar.e2e.acceptance.utils.RestAssuredResponseAssert;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

class LoginUserFeatureTest extends FeatureTest {

    @Test
    @DisplayName("Login with an existing username and password")
    void login_existing_username_password() {
        // Given:
        // An existing credentials with username, password
        final var requestParameters = new HashMap<>(AcceptanceFixtures.UserFixture.EXISTING_USER_PARAMETERS);
        requestParameters.remove("email");

        // When
        // A login request is sent to /auth
        final var response =
                RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when().contentType(ContentType.JSON)
                        .post("/auth/");

        // Then:
        // The code must be 200 and the response must contain the jwt associated with the user
        RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.OK).hasNonEmptyJsonPath("token");
    }

    @Test
    @DisplayName("Login with wrong credentials results in bad request")
    void login_wrong_credentials_result_bad_request() {
        // Given:
        // An existing credentials with username, password
        final var requestParameters = Map.of("username", "12345", "email", "12345@email.com");

        // When:
        // A login request is sent to /auth
        final var response =
                RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when().contentType(ContentType.JSON)
                        .post("/auth/");

        // Then:
        // The code must be 400 and The response must contain the jwt associated with the user

        RestAssuredResponseAssert.assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST).hasNonEmptyJsonPath("timestamp")
                .hasJsonPathValue("type", "WRONG_PARAMETERS").hasJsonPathValue("reason", "Wrong user credentials");
    }
}
