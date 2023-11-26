package com.github.mariocalin.blablakar.e2e.acceptance.features;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.util.HashMap;
import java.util.Map;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ContextConfiguration(classes = ContextConfiguration.class)
public abstract class FeatureTest {

    private static String authToken;

    @Value("${server.port}")
    private int serverPort;

    protected static String getCurrentUserId() {
        return UserFixture.TEST_USER_ID;
    }

    private static synchronized void createAndLoginCurrentUser() {
        if (authToken == null) {
            // Create test user
            final var username = UserFixture.TEST_USER_PARAMETERS.get("username");
            final var email = UserFixture.TEST_USER_PARAMETERS.get("email");
            final var password = UserFixture.TEST_USER_PARAMETERS.get("password");
            var requestParameters = Map.of("userName", username, "email", email, "password", password);

            var response =
                    RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when().contentType(ContentType.JSON)
                            .post("/v1/user/register");

            UserFixture.TEST_USER_ID = response.getBody().jsonPath().get("userId");

            // Login with the test user
            requestParameters = new HashMap<>(UserFixture.TEST_USER_PARAMETERS);
            requestParameters.remove("email");

            response =
                    RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when().contentType(ContentType.JSON)
                            .post("/auth/");

            authToken = response.jsonPath().getString("token");
        }
    }

    @BeforeAll
    void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = serverPort;

        createAndLoginCurrentUser();
    }

    protected RequestSpecification getCurrentUserRequestAuthorization() {
        return RestAssured.given().request().headers("Authorization", "Bearer " + authToken);
    }

    public static class UserFixture {

        public static final Map<String, String> TEST_USER_PARAMETERS =
                Map.of("username", "testuser", "password", "testpassword", "email", "testuser@email.com");

        public static String TEST_USER_ID = "";
    }
}
