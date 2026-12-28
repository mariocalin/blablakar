package com.github.mariocalin.blablakar.app.config.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.mariocalin.blablakar.app.auth.in.jwt.TokenProvider;
import com.github.mariocalin.blablakar.app.auth.in.web.v1.AuthController;
import com.github.mariocalin.blablakar.app.shared.web.ApiExceptionHandler;
import com.github.mariocalin.blablakar.app.trip.in.web.v1.TripController;
import com.github.mariocalin.blablakar.app.trip.in.web.v1.TripResourceMapper;
import com.github.mariocalin.blablakar.app.user.in.web.v1.UserController;
import com.github.mariocalin.blablakar.app.vehicle.in.web.v1.VehicleController;
import com.github.mariocalin.blablakar.app.vehicle.in.web.v1.VehicleResourceMapper;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/** The document that Springdoc generates from the real controllers, without a database. */
@SpringBootTest(
    properties = {
      "spring.autoconfigure.exclude="
          + "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,"
          + "org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration"
    })
class OpenApiConfigTest {

  private static final String REGISTER = "$.paths['/api/v1/user/register'].post";
  private static final String CREATE_VEHICLE = "$.paths['/api/v1/vehicle/'].post";
  private static final String CREATE_TOKEN = "$.paths['/api/token'].post";
  private static final String SCHEMAS = "$.components.schemas";
  private static final Path DOCUMENT_FILE = Path.of("target", "openapi.json");

  @MockitoBean private CommandBus commandBus;
  @MockitoBean private QueryBus queryBus;
  @MockitoBean private TokenProvider tokenProvider;

  private final WebApplicationContext context;
  private ResultActions document;

  OpenApiConfigTest(final WebApplicationContext context) {
    this.context = context;
  }

  @BeforeEach
  void readTheDocument() throws Exception {
    final MockMvc mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    document = mockMvc.perform(get("/api/openapi")).andExpect(status().isOk());
  }

  @Test
  void the_endpoints_need_a_token_by_default() throws Exception {
    document
        .andExpect(jsonPath("$.security[0].token").exists())
        .andExpect(jsonPath(CREATE_VEHICLE + ".security").doesNotExist())
        .andExpect(jsonPath(CREATE_VEHICLE + ".responses['401']").exists());
  }

  @Test
  void the_registration_is_public() throws Exception {
    document
        .andExpect(jsonPath(REGISTER + ".security").value(empty()))
        .andExpect(jsonPath(REGISTER + ".responses['401']").doesNotExist());
  }

  @Test
  void the_login_needs_the_credentials() throws Exception {
    document.andExpect(jsonPath(CREATE_TOKEN + ".security[0].credentials").exists());
  }

  @Test
  void a_creation_answers_201_with_the_resource() throws Exception {
    document
        .andExpect(jsonPath(CREATE_VEHICLE + ".responses['200']").doesNotExist())
        .andExpect(
            jsonPath(
                    CREATE_VEHICLE + ".responses['201'].content['application/json'].schema['$ref']")
                .value("#/components/schemas/VehicleResource"));
  }

  @Test
  void a_wrong_request_answers_an_api_error() throws Exception {
    document.andExpect(
        jsonPath(CREATE_VEHICLE + ".responses['400'].content['application/json'].schema['$ref']")
            .value("#/components/schemas/ApiError"));
  }

  @Test
  void the_fields_are_required_unless_they_are_nullable() throws Exception {
    document
        .andExpect(
            jsonPath(SCHEMAS + ".CreateVehicleRequest.required")
                .value(containsInAnyOrder("model", "seats", "licensePlate")))
        .andExpect(
            jsonPath(SCHEMAS + ".LocationResource.required")
                .value(containsInAnyOrder("latitude", "longitude")))
        .andExpect(
            jsonPath(SCHEMAS + ".AccessTokenResource.required")
                .value(containsInAnyOrder("access_token", "token_type", "expires_in")));
  }

  @Test
  void the_limits_of_the_username_are_in_the_document() throws Exception {
    document
        .andExpect(
            jsonPath(SCHEMAS + ".RegisterUserRequest.properties.username.minLength").value(5))
        .andExpect(
            jsonPath(SCHEMAS + ".RegisterUserRequest.properties.username.maxLength").value(24));
  }

  @Test
  void the_status_of_a_trip_has_its_values() throws Exception {
    document.andExpect(
        jsonPath(SCHEMAS + ".TripResource.properties.status.enum")
            .value(containsInAnyOrder("PENDING", "COMPLETED")));
  }

  @Test
  void a_seat_request_answers_404_when_the_trip_does_not_exist() throws Exception {
    document
        .andExpect(
            jsonPath("$.paths['/api/v1/trip/{tripId}/seat-request'].post.responses['404']")
                .exists())
        .andExpect(
            jsonPath(SCHEMAS + ".ApiError.properties.type.enum")
                .value(not(hasItem("TRIP_DOES_NOT_EXIST"))));
  }

  @Test
  void the_types_of_the_errors_include_the_business_errors() throws Exception {
    document.andExpect(
        jsonPath(SCHEMAS + ".ApiError.properties.type.enum")
            .value(hasItems("WRONG_PARAMETERS", "NOT_FOUND", "LICENSE_PLATE_ALREADY_EXISTS")));
  }

  /** {@code make openapi} runs this test, and generates the client of the SPA from the file. */
  @Test
  void the_document_is_written_to_a_file() throws Exception {
    final String json =
        document.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

    Files.createDirectories(DOCUMENT_FILE.getParent());
    Files.writeString(DOCUMENT_FILE, json);

    assertThat(DOCUMENT_FILE).isNotEmptyFile();
  }

  @Configuration
  @EnableAutoConfiguration
  @Import({
    OpenApiConfig.class,
    RequiredComponentsConverter.class,
    ApiExceptionHandler.class,
    AuthController.class,
    UserController.class,
    VehicleController.class,
    VehicleResourceMapper.class,
    TripController.class,
    TripResourceMapper.class
  })
  static class TestApplication {}
}
