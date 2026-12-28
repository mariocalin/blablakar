package com.github.mariocalin.blablakar.app.config.openapi;

import com.github.mariocalin.blablakar.app.shared.web.ApiError;
import com.github.mariocalin.blablakar.core.trip.application.command.CreateTripCommandHandlerError;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommandHandlerError;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommandHandlerError;
import com.github.mariocalin.blablakar.core.vehicle.application.command.CreateVehicleCommandHandlerError;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The parts of the OpenAPI document that belong to the whole API. Springdoc generates the rest from
 * the controllers and their records.
 */
@Configuration
public class OpenApiConfig {

  /** The token of {@code POST /api/token}. Every endpoint needs it unless it says otherwise. */
  private static final String TOKEN = "token";

  /** The email and the password, only for {@code POST /api/token}. */
  public static final String CREDENTIALS = "credentials";

  /** The errors of the commands that the controllers send. Their names are the types of the API. */
  private static final List<Class<? extends Enum<?>>> BUSINESS_ERRORS =
      List.of(
          RegisterUserCommandHandlerError.class,
          CreateVehicleCommandHandlerError.class,
          CreateTripCommandHandlerError.class,
          RequestSeatCommandHandlerError.class);

  @Bean
  public OpenAPI openApi() {
    return new OpenAPI()
        .info(new Info().title("Blablakar").description("Share car trips.").version("v1"))
        .servers(List.of(new Server().url("/")))
        .components(
            new Components()
                .addSecuritySchemes(TOKEN, httpScheme("bearer").bearerFormat("JWT"))
                .addSecuritySchemes(CREDENTIALS, httpScheme("basic")))
        .addSecurityItem(new SecurityRequirement().addList(TOKEN));
  }

  /** Lists the values of the type of an error, so that the clients know all of them. */
  @Bean
  public OpenApiCustomizer errorTypes() {
    return document -> {
      final String name = ApiError.class.getSimpleName();
      final Schema<?> apiError =
          Objects.requireNonNull(
              document.getComponents().getSchemas().get(name), "No endpoint documents " + name);
      apiError.addProperty("type", new StringSchema()._enum(namesOfTheErrors()));
    };
  }

  private static List<String> namesOfTheErrors() {
    final Stream<String> generalErrors =
        Stream.of(ApiError.WRONG_PARAMETERS, ApiError.NOT_FOUND, ApiError.INTERNAL_ERROR);
    final Stream<String> businessErrors =
        BUSINESS_ERRORS.stream()
            .flatMap(errors -> Arrays.stream(errors.getEnumConstants()))
            // The API answers it with a 404, and the type NOT_FOUND
            .filter(error -> error != RequestSeatCommandHandlerError.TRIP_DOES_NOT_EXIST)
            .map(Enum::name);
    return Stream.concat(generalErrors, businessErrors).distinct().toList();
  }

  private static SecurityScheme httpScheme(final String scheme) {
    return new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme(scheme);
  }
}
