package com.github.mariocalin.blablakar.acceptance;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.acceptance.api.BlablakarApi;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Map;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * The traces that the application sends to Grafana. It only runs with {@code grafana.url}, as {@code
 * make e2e} does, because the other environments have no Grafana.
 */
@EnabledIfSystemProperty(named = "grafana.url", matches = ".+")
class TracesTest {

  /** The application sends the spans in groups, every few seconds. */
  private static final Duration TRACE_TIMEOUT = Duration.ofSeconds(20);

  private final BlablakarApi api = new BlablakarApi();

  @Test
  void the_trace_of_a_registration_has_the_id_of_the_user_and_no_personal_data()
      throws InterruptedException {
    final var user = new Person();
    final String userId = register(user);

    final Response trace = waitForTrace("RegisterUserCommand", "result.userId", userId);

    assertThat(tagsOf(trace, "RegisterUserCommand")).containsEntry("ending", "done");
    assertThat(trace.asString()).doesNotContain(user.email, user.username, user.password);
  }

  @Test
  void the_trace_of_a_seat_request_has_the_notification_that_it_causes()
      throws InterruptedException {
    logInAs(new Person());
    final String tripId = createTrip();
    final var passenger = new Person();
    final String passengerId = logInAs(passenger);
    assertThat(api.requestSeat(tripId).statusCode()).isEqualTo(201);

    final Response trace = waitForTrace("RequestSeatCommand", "command.tripId", tripId);

    assertThat(tagsOf(trace, "RequestSeatCommand"))
        .containsEntry("command.userId", passengerId)
        .containsEntry("ending", "done");
    assertThat(tagsOf(trace, "SendNotificationCommand"))
        .containsEntry("command.tripId", tripId)
        .containsEntry("ending", "done");
  }

  private String register(final Person person) {
    final Response response =
        api.registerUser(
            Map.of(
                "username", person.username,
                "email", person.email,
                "password", person.password));
    return response.then().statusCode(201).extract().path("userId");
  }

  private String logInAs(final Person person) {
    final String userId = register(person);
    api.authenticateWith(
        api.logIn(person.email, person.password)
            .then()
            .statusCode(200)
            .extract()
            .path("access_token"));
    return userId;
  }

  private String createTrip() {
    final String vehicleId =
        api.createVehicle(
                Map.of(
                    "model",
                    "Dacia Sandero",
                    "seats",
                    4,
                    "licensePlate",
                    Model.randomLicensePlate()))
            .then()
            .statusCode(201)
            .extract()
            .path("id");
    return api.createTrip(
            Map.of(
                "vehicleId", vehicleId,
                "name", "Weekend trip",
                "date", OffsetDateTime.now(ZoneOffset.UTC).plusDays(1).toString(),
                "origin", Map.of("latitude", 38.0, "longitude", -1.1),
                "destination", Map.of("latitude", 40.4, "longitude", -3.6)))
        .then()
        .statusCode(201)
        .extract()
        .path("id");
  }

  /** The trace of a command, found by one of its tags, as a person does in the page of Grafana. */
  private static Response waitForTrace(final String command, final String tag, final String value)
      throws InterruptedException {
    final var deadline = Instant.now().plus(TRACE_TIMEOUT);
    String traceId = findTraceId(command, tag, value);
    while (traceId == null && Instant.now().isBefore(deadline)) {
      Thread.sleep(Duration.ofMillis(250));
      traceId = findTraceId(command, tag, value);
    }
    assertThat(traceId).as("Id of the trace of %s with %s=%s", command, tag, value).isNotNull();
    return tempo()
        .get("/api/v2/traces/{traceId}", traceId)
        .then()
        .statusCode(200)
        .extract()
        .response();
  }

  /** The id of the first trace that matches, or null while there is none. */
  private static String findTraceId(final String command, final String tag, final String value) {
    return tempo()
        .queryParam("q", "{ name = \"%s\" && span.%s = \"%s\" }".formatted(command, tag, value))
        .get("/api/search")
        .then()
        .statusCode(200)
        .extract()
        .path("traces[0].traceID");
  }

  /** Tempo keeps the traces. Only Grafana can be reached from this machine, so it is the way in. */
  private static RequestSpecification tempo() {
    return RestAssured.given()
        .baseUri(System.getProperty("grafana.url"))
        .basePath("/api/datasources/proxy/uid/tempo");
  }

  private static Map<String, String> tagsOf(final Response trace, final String command) {
    return trace
        .jsonPath()
        .param("command", command)
        .get(
            "trace.resourceSpans.scopeSpans.flatten().spans.flatten()"
                + ".find { it.name == command }"
                + ".attributes.collectEntries { [it.key, it.value.stringValue] }");
  }

  private static class Person {
    private final String username = RandomStringUtils.insecure().nextAlphabetic(12);
    // In lowercase, as the application stores it. If not, the test would not find it in the traces
    private final String email =
        RandomStringUtils.insecure().nextAlphabetic(12).toLowerCase(Locale.ROOT) + "@mail.com";
    private final String password = RandomStringUtils.insecure().nextAlphabetic(12);
  }
}
