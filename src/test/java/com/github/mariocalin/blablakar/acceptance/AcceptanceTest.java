package com.github.mariocalin.blablakar.acceptance;

import com.github.mariocalin.blablakar.config.test.AcceptanceFixtures;
import com.github.mariocalin.blablakar.core.user.domain.UserId;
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

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("acceptance")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ContextConfiguration(classes = ContextConfiguration.class)
public abstract class AcceptanceTest {

    private static String authToken;

    @Value("${server.port}")
    private int serverPort;

    protected synchronized static String getCurrentUserAuthToken() {
        if (authToken == null) {
            authToken = loginAndRetrieveToken();
        }
        return authToken;
    }

    protected static UserId getCurrentUserId() {
        return AcceptanceFixtures.UserFixture.EXISTING_USER_ID;
    }

    private static String loginAndRetrieveToken() {
        final var requestParameters = new HashMap<>(AcceptanceFixtures.UserFixture.EXISTING_USER_PARAMETERS);
        requestParameters.remove("email");

        final var response = RestAssured.given().request().contentType(ContentType.JSON).body(requestParameters).when()
                .contentType(ContentType.JSON).post("/auth/");

        return response.jsonPath().getString("token");
    }

    protected RequestSpecification getCurrentUserRequestAuthorization() {
        return RestAssured.given().request().headers("Authorization" , "Bearer " + getCurrentUserAuthToken());
    }

    @BeforeAll
    void setup() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = serverPort;
    }
}
