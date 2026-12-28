package com.github.mariocalin.blablakar.app.vehicle.in.web.v1;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.mariocalin.blablakar.app.shared.web.ApiExceptionHandler;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.vehicle.application.query.FindVehicleByIdAndOwnerIdQuery;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class VehicleControllerTest {

  private static final UserId USER_ID = UserId.generate();

  private final QueryBus queryBus = mock(QueryBus.class);
  private final CommandBus commandBus = mock(CommandBus.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(
              new VehicleController(queryBus, commandBus, new VehicleResourceMapper()))
          .setControllerAdvice(new ApiExceptionHandler())
          .build();

  @Test
  void createVehicle_withoutRequiredParameters_isRejected() throws Exception {
    mockMvc
        .perform(post("/api/v1/vehicle/").contentType(MediaType.APPLICATION_JSON).content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.model").isNotEmpty())
        .andExpect(jsonPath("$.error.seats").isNotEmpty())
        .andExpect(jsonPath("$.error.licensePlate").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void createVehicle_withZeroSeats_isRejected() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/vehicle/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "model": "Dacia Sandero",
                      "seats": 0,
                      "licensePlate": "ES1234BCD"
                    }
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.seats").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void createVehicle_withTooLongModel_isRejected() throws Exception {
    mockMvc
        .perform(
            post("/api/v1/vehicle/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "model": "%s",
                      "seats": 4,
                      "licensePlate": "ES1234BCD"
                    }
                    """
                        .formatted("a".repeat(101))))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.model").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @ParameterizedTest
  @ValueSource(strings = {"1899-12-31", "+10000-01-01"})
  void createVehicle_withRegistrationDateOutOfRange_isRejected(final String date) throws Exception {
    mockMvc
        .perform(
            post("/api/v1/vehicle/")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                      "model": "Dacia Sandero",
                      "seats": 4,
                      "licensePlate": "ES1234BCD",
                      "registrationDate": "%s"
                    }
                    """
                        .formatted(date)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.registrationDate").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void findVehicle_thatTheUserDoesNotHave_isNotFound() throws Exception {
    logIn();
    final var vehicleId = VehicleId.generate();
    when(queryBus.handle(new FindVehicleByIdAndOwnerIdQuery(vehicleId, USER_ID)))
        .thenReturn(Optional.empty());

    mockMvc
        .perform(get("/api/v1/vehicle/" + vehicleId.value()))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.type").value("NOT_FOUND"))
        .andExpect(jsonPath("$.reason").value("The vehicle does not exist"));
  }

  @AfterEach
  void logOut() {
    SecurityContextHolder.clearContext();
  }

  private static void logIn() {
    final Jwt token =
        Jwt.withTokenValue("token")
            .header("alg", "none")
            .subject(USER_ID.value().toString())
            .build();
    SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token));
  }
}
