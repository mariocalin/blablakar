package com.github.mariocalin.blablakar.app.trip.in.web.v1;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.mariocalin.blablakar.app.shared.web.ApiExceptionHandler;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommand;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommandHandlerError;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest.TripSeatRequestStatus;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class TripControllerTest {

  private static final String TRIP_ID = "5a6f0c1e-8a43-4a57-9d0e-2f6c1b7d9e11";
  private static final UserId USER_ID = UserId.generate();

  private final CommandBus commandBus = mock(CommandBus.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(
              new TripController(mock(QueryBus.class), commandBus, new TripResourceMapper()))
          .setControllerAdvice(new ApiExceptionHandler())
          .build();

  @Test
  void createTrip_withoutVehicle_isRejected() throws Exception {
    createTrip(
            """
            {
              "name": "Trip from Murcia to Madrid",
              "date": "2030-01-01T10:00:00Z",
              "origin": {"latitude": 38.0, "longitude": -1.1},
              "destination": {"latitude": 40.4, "longitude": -3.6}
            }
            """)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.vehicleId").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void createTrip_withoutOriginAndDestination_isRejected() throws Exception {
    createTrip(
            """
            {
              "vehicleId": "0b0e7a34-6a0c-4b5e-9d1a-3f3c8f1f2a10",
              "name": "Trip from Murcia to Madrid",
              "date": "2030-01-01T10:00:00Z"
            }
            """)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.origin").isNotEmpty())
        .andExpect(jsonPath("$.error.destination").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void createTrip_withDateWithoutOffset_isRejected() throws Exception {
    createTrip(
            """
            {
              "vehicleId": "0b0e7a34-6a0c-4b5e-9d1a-3f3c8f1f2a10",
              "name": "Trip from Murcia to Madrid",
              "date": "2030-01-01T10:00:00",
              "origin": {"latitude": 38.0, "longitude": -1.1},
              "destination": {"latitude": 40.4, "longitude": -3.6}
            }
            """)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.date").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void createTrip_withZeroSeats_isRejected() throws Exception {
    createTrip(
            """
            {
              "vehicleId": "0b0e7a34-6a0c-4b5e-9d1a-3f3c8f1f2a10",
              "name": "Trip from Murcia to Madrid",
              "date": "2030-01-01T10:00:00Z",
              "origin": {"latitude": 38.0, "longitude": -1.1},
              "destination": {"latitude": 40.4, "longitude": -3.6},
              "seats": 0
            }
            """)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.seats").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @ParameterizedTest
  @CsvSource({
    "90.1, 0, origin.latitude",
    "-90.1, 0, origin.latitude",
    "0, 180.1, origin.longitude",
    "0, -180.1, origin.longitude",
    "\"NaN\", 0, origin.latitude",
    "null, 0, origin.latitude"
  })
  void createTrip_withWrongLocation_isRejected(
      final String latitude, final String longitude, final String field) throws Exception {
    createTrip(
            """
            {
              "vehicleId": "0b0e7a34-6a0c-4b5e-9d1a-3f3c8f1f2a10",
              "name": "Trip from Murcia to Madrid",
              "date": "2030-01-01T10:00:00Z",
              "origin": {"latitude": %s, "longitude": %s},
              "destination": {"latitude": 40.4, "longitude": -3.6}
            }
            """
                .formatted(latitude, longitude))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error['" + field + "']").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void createTrip_afterYear9999_isRejected() throws Exception {
    createTrip(
            """
            {
              "vehicleId": "0b0e7a34-6a0c-4b5e-9d1a-3f3c8f1f2a10",
              "name": "Trip from Murcia to Madrid",
              "date": "+10000-01-01T10:00:00Z",
              "origin": {"latitude": 38.0, "longitude": -1.1},
              "destination": {"latitude": 40.4, "longitude": -3.6}
            }
            """)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.date").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @ParameterizedTest
  @MethodSource("wrongNames")
  void createTrip_withWrongName_isRejected(final String name) throws Exception {
    createTrip(
            """
            {
              "vehicleId": "0b0e7a34-6a0c-4b5e-9d1a-3f3c8f1f2a10",
              "name": "%s",
              "date": "2030-01-01T10:00:00Z",
              "origin": {"latitude": 38.0, "longitude": -1.1},
              "destination": {"latitude": 40.4, "longitude": -3.6}
            }
            """
                .formatted(name))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.name").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  private static List<String> wrongNames() {
    return List.of("", "   ", "a".repeat(201));
  }

  @Test
  void requestSeat_returnsTheRequest() throws Exception {
    logIn();
    when(commandBus.handle(new RequestSeatCommand(TripId.from(TRIP_ID), USER_ID)))
        .thenReturn(
            Result.ok(
                new TripSeatRequest(
                    USER_ID,
                    OffsetDateTime.parse("2030-01-01T10:00:00Z"),
                    TripSeatRequestStatus.REQUESTED)));

    mockMvc
        .perform(post("/api/v1/trip/" + TRIP_ID + "/seat-request"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.tripId").value(TRIP_ID))
        .andExpect(jsonPath("$.requestDate").isNotEmpty())
        .andExpect(jsonPath("$.status").value("REQUESTED"));
  }

  @Test
  void requestSeat_whenItIsNotAllowed_isRejected() throws Exception {
    logIn();
    when(commandBus.handle(any(RequestSeatCommand.class)))
        .thenReturn(Result.error(RequestSeatCommandHandlerError.NO_SEATS_AVAILABLE));

    mockMvc
        .perform(post("/api/v1/trip/" + TRIP_ID + "/seat-request"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("NO_SEATS_AVAILABLE"))
        .andExpect(jsonPath("$.reason").value("The trip has no available seats"));
  }

  @Test
  void requestSeat_inTripThatDoesNotExist_isNotFound() throws Exception {
    logIn();
    when(commandBus.handle(any(RequestSeatCommand.class)))
        .thenReturn(Result.error(RequestSeatCommandHandlerError.TRIP_DOES_NOT_EXIST));

    mockMvc
        .perform(post("/api/v1/trip/" + TRIP_ID + "/seat-request"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.type").value("NOT_FOUND"))
        .andExpect(jsonPath("$.reason").value("The trip does not exist"));
  }

  @Test
  void requestSeat_withWrongTripId_isRejected() throws Exception {
    mockMvc
        .perform(post("/api/v1/trip/not-an-id/seat-request"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.tripId").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  private static void logIn() {
    final Jwt token =
        Jwt.withTokenValue("token")
            .header("alg", "none")
            .subject(USER_ID.value().toString())
            .build();
    SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(token));
  }

  @AfterEach
  void logOut() {
    SecurityContextHolder.clearContext();
  }

  private ResultActions createTrip(final String body) throws Exception {
    return mockMvc.perform(
        post("/api/v1/trip/").contentType(MediaType.APPLICATION_JSON).content(body));
  }
}
