package com.github.mariocalin.blablakar.acceptance;

import com.github.mariocalin.blablakar.config.test.AcceptanceFixtures;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.util.HashMap;
import java.util.Map;

import static com.github.mariocalin.blablakar.utils.RestAssuredResponseAssert.assertThat;

class LoginUserFeatureIT extends AcceptanceTest {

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
        // The code must be 200
        assertThat(response).hasStatusCode(HttpStatus.OK);

        // And:
        // The response must contain the jwt associated with the user
        assertThat(response).hasNonEmptyJsonPath("token");
    }

    @Test
    @DisplayName("Login with wrong credentials results in bad request")
    void login_wrong_credentials_result_bad_request() {
        // Given:
        // An existing credentials with username, password
        final var requestParameters = Map.of("username" , "12345" , "email" , "12345@email.com");

        // When:
        // A login request is sent to /auth
        final var response =
                RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when().contentType(ContentType.JSON)
                        .post("/auth/");

        // Then:
        // The code must be 400

        assertThat(response).hasStatusCode(HttpStatus.BAD_REQUEST);

        // And:
        // The response must contain the jwt associated with the user
        assertThat(response).hasNonEmptyJsonPath("timestamp").hasJsonPathValue("type" , "WRONG_PARAMETERS")
                .hasJsonPathValue("reason" , "Wrong user credentials");
    }
}
