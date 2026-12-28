package com.github.mariocalin.blablakar.app.user.in.web.v1;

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
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommand;
import com.github.mariocalin.blablakar.core.user.application.command.RegisterUserCommandHandlerError;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class UserControllerTest {

  private final CommandBus commandBus = mock(CommandBus.class);
  private final MockMvc mockMvc =
      MockMvcBuilders.standaloneSetup(new UserController(mock(QueryBus.class), commandBus))
          .setControllerAdvice(new ApiExceptionHandler())
          .build();

  @ParameterizedTest(name = "{0}")
  @CsvSource(
      delimiter = '|',
      quoteCharacter = '`',
      textBlock =
          """
          username | {"email": "jane@mail.com", "password": "12345ABCDE"}
          email    | {"username": "janedoe", "password": "12345ABCDE"}
          password | {"username": "janedoe", "email": "jane@mail.com"}
          """)
  void registerUser_withoutRequiredParameter_isRejected(
      final String missingParameter, final String body) throws Exception {
    mockMvc
        .perform(
            post("/api/v1/user/register").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.timestamp").isNotEmpty())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error." + missingParameter).isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @ParameterizedTest(name = "{0}")
  @CsvSource({
    "73 ASCII characters, 73, x",
    // 37 characters, but 74 bytes in UTF-8
    "37 two-byte characters, 37, ñ"
  })
  void registerUser_withPasswordLongerThan72Bytes_isRejected(
      final String description, final int length, final String character) throws Exception {
    final String body =
        """
        {"email": "jane@mail.com", "username": "janedoe", "password": "%s"}
        """
            .formatted(character.repeat(length));

    mockMvc
        .perform(
            post("/api/v1/user/register").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error.password").isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @ParameterizedTest
  @CsvSource({
    "jane, janedoe, 12345ABCDE, email",
    "jane@localhost, janedoe, 12345ABCDE, email",
    "jane@mail.com, jane, 12345ABCDE, username",
    "jane@mail.com, janedoejanedoejanedoejane, 12345ABCDE, username",
    "jane@mail.com, '     ', 12345ABCDE, username",
    "jane@mail.com, janedoe, 12345, password",
    "jane@mail.com, janedoe, '      ', password"
  })
  void registerUser_withWrongValue_isRejected(
      final String email, final String username, final String password, final String field)
      throws Exception {
    final String body =
        """
        {"email": "%s", "username": "%s", "password": "%s"}
        """
            .formatted(email, username, password);

    mockMvc
        .perform(
            post("/api/v1/user/register").contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("WRONG_PARAMETERS"))
        .andExpect(jsonPath("$.error." + field).isNotEmpty());

    verifyNoInteractions(commandBus);
  }

  @Test
  void registerUser_whenUserAlreadyExists_isRejected() throws Exception {
    when(commandBus.handle(any(RegisterUserCommand.class)))
        .thenReturn(Result.error(RegisterUserCommandHandlerError.USER_ALREADY_EXISTS));

    mockMvc
        .perform(
            post("/api/v1/user/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"email": "jane@mail.com", "username": "janedoe", "password": "12345ABCDE"}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.type").value("USER_ALREADY_EXISTS"))
        .andExpect(jsonPath("$.reason").value("User already exists"));
  }
}
