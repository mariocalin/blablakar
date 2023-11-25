package com.github.mariocalin.blablakar.utils;

import io.restassured.response.Response;
import org.assertj.core.api.AbstractAssert;
import org.assertj.core.api.Assertions;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public class RestAssuredResponseAssert extends AbstractAssert<RestAssuredResponseAssert, Response> {
    private static final double TOLERANCE = 0.001;

    private RestAssuredResponseAssert(final Response actual) {
        super(actual, RestAssuredResponseAssert.class);
    }

    public static RestAssuredResponseAssert assertThat(final Response actual) {
        return new RestAssuredResponseAssert(actual);
    }

    public RestAssuredResponseAssert hasStatusCode(final HttpStatus expectedStatusCode) {
        isNotNull();

        final HttpStatus actualStatusCode = HttpStatus.valueOf(actual.getStatusCode());
        Assertions.assertThat(actualStatusCode)
                .overridingErrorMessage("Expected status code to be <%s> but was <%s>.", expectedStatusCode, actualStatusCode)
                .isEqualTo(expectedStatusCode);

        return this;
    }

    public RestAssuredResponseAssert hasJsonPathValue(final String jsonPath, final String expectedValue) {
        isNotNull();

        final String actualValue = actual.body().jsonPath().getString(jsonPath);
        Assertions.assertThat(actualValue)
                .overridingErrorMessage("Expected JSON path <%s> to have value <%s> but was <%s>.", jsonPath, expectedValue, actualValue)
                .isEqualTo(expectedValue);

        return this;
    }

    public RestAssuredResponseAssert hasJsonPathIntegerValue(final String jsonPath, final Integer expectedValue) {
        isNotNull();

        final Object actualValue = Integer.parseInt(actual.body().jsonPath().getString(jsonPath));
        Assertions.assertThat(actualValue)
                .overridingErrorMessage("Expected JSON path <%s> to have value <%s> but was <%s>.", jsonPath, expectedValue, actualValue)
                .isEqualTo(expectedValue);

        return this;
    }

    public RestAssuredResponseAssert hasNonEmptyJsonPath(final String jsonPath) {
        isNotNull();

        final Object actualValue = actual.body().jsonPath().get(jsonPath);
        Assertions.assertThat(actualValue).overridingErrorMessage("Expected JSON path <%s> to have a non-empty value.", jsonPath)
                .isNotNull().satisfies(value -> Assertions.assertThat(value.toString()).isNotEmpty());

        return this;
    }

    public RestAssuredResponseAssert jsonPathNotPresent(final String jsonPath) {
        isNotNull();

        final Object actualValue = actual.jsonPath().get(jsonPath);
        Assertions.assertThat(actualValue)
                .overridingErrorMessage("Expected JSON path <%s> to be not present, but found value <%s>.", jsonPath, actualValue).isNull();

        return this;
    }

    public RestAssuredResponseAssert hasHeaderWithValue(final String headerName, final String expectedValue) {
        isNotNull();

        final String actualValue = actual.getHeader(headerName);
        Assertions.assertThat(actualValue)
                .overridingErrorMessage("Expected header <%s> to have value <%s> but was <%s>.", headerName, expectedValue, actualValue)
                .isEqualTo(expectedValue);

        return this;
    }

    public RestAssuredResponseAssert hasSameBodyAs(final Response response) {
        isNotNull();

        Assertions.assertThat(actual.getBody().asString()).overridingErrorMessage(
                () -> String.format("Expected response body to be the same as <%s> but was <%s>. Response: %s", actual.getBody().asString(),
                        response.getBody().asString(), response.asString())).isEqualToIgnoringWhitespace(response.getBody().asString());

        return this;
    }

    public RestAssuredResponseAssert hasJsonPathDateValue(final String jsonPath, final LocalDateTime expectedValue) {
        isNotNull();

        final String actualValue = actual.jsonPath().get(jsonPath);
        final var actualDate = LocalDateTime.parse(actualValue);

        Assertions.assertThat(actualDate)
                .overridingErrorMessage("Expected date to have value <%s> but was <%s>.", expectedValue, actualValue)
                .isEqualToIgnoringSeconds(expectedValue);

        return this;
    }

    public RestAssuredResponseAssert hasJsonPathDoubleValue(final String jsonPath, final Double expectedValue) {
        isNotNull();

        final Double actualValue = Double.parseDouble(actual.body().jsonPath().getString(jsonPath));

        Assertions.assertThat(actualValue)
                .overridingErrorMessage("Expected JSON path <%s> to have Double value <%s> but was <%s>.", jsonPath, expectedValue,
                        actualValue).isEqualTo(expectedValue, Assertions.offset(TOLERANCE));

        return this;
    }
}
