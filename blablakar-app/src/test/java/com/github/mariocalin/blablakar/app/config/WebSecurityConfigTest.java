package com.github.mariocalin.blablakar.app.config;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.github.mariocalin.blablakar.app.config.jwt.JwtConfig;
import com.github.mariocalin.blablakar.app.config.security.UserSubjectDetails;
import com.github.mariocalin.blablakar.app.shared.web.ApiExceptionHandler;
import com.github.mariocalin.blablakar.core.user.application.UserRepository;
import com.github.mariocalin.blablakar.core.user.domain.Email;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/** The security filters alone, without the controllers or the rest of the application. */
@SpringJUnitWebConfig({
  WebSecurityConfig.class,
  JwtConfig.class,
  ClockConfig.class,
  UserSubjectDetails.class,
  ApiExceptionHandler.class
})
@EnableWebMvc
@TestPropertySource(
    properties = {
      "jwt.secret=a2tra2tra2tra2tra2tra2tra2tra2tra2tra2tra2s=",
      "jwt.expiration=3600000"
    })
class WebSecurityConfigTest {

  private final MockMvc mockMvc;

  @MockitoBean private UserRepository userRepository;

  WebSecurityConfigTest(final WebApplicationContext context) {
    this.mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  void the_metadata_of_the_api_does_not_claim_tokens_bound_to_a_certificate() throws Exception {
    mockMvc
        .perform(get("/.well-known/oauth-protected-resource"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.bearer_methods_supported[0]").value("header"))
        .andExpect(jsonPath("$.tls_client_certificate_bound_access_tokens").value(false));
  }

  @ParameterizedTest
  @ValueSource(strings = {"/", "/trips/1", "/main.js"})
  void the_spa_does_not_need_a_token(final String path) throws Exception {
    // There are no controllers or files here, so a public path gets a 404 instead of a 401
    mockMvc.perform(get(path)).andExpect(status().isNotFound());
  }

  @ParameterizedTest
  @ValueSource(strings = {"/api/v1/user", "/api/v1/nothing", "/api/openapi", "/api"})
  void the_api_needs_a_token(final String path) throws Exception {
    mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
  }

  @Test
  void a_post_outside_the_api_is_denied() throws Exception {
    mockMvc.perform(post("/trips")).andExpect(status().isUnauthorized());
  }

  @Test
  void a_login_with_wrong_credentials_is_unauthorized() throws Exception {
    when(userRepository.findByEmail(Email.from("jane@mail.com"))).thenReturn(Optional.empty());

    mockMvc
        .perform(post("/api/token").with(httpBasic("jane@mail.com", "wrong")))
        .andExpect(status().isUnauthorized())
        .andExpect(
            header().string("WWW-Authenticate", "Basic realm=\"Blablakar\", charset=\"UTF-8\""));
  }

  @Test
  void a_login_that_cannot_be_checked_is_an_internal_error() throws Exception {
    when(userRepository.findByEmail(Email.from("jane@mail.com")))
        .thenThrow(new DataAccessResourceFailureException("The database is down"));

    mockMvc
        .perform(post("/api/token").with(httpBasic("jane@mail.com", "12345ABCDE")))
        .andExpect(status().isInternalServerError())
        .andExpect(header().doesNotExist("WWW-Authenticate"))
        .andExpect(jsonPath("$.type").value("INTERNAL_ERROR"));
  }
}
