package com.github.mariocalin.blablakar.app.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/**
 * The static resources alone, without security or controllers. The files are the build of {@code
 * blablakar-web}, which is on the classpath of the tests.
 */
@SpringJUnitWebConfig({SpaConfig.class, SpaConfigTest.WebMvc.class})
class SpaConfigTest {

  private static final String PAGE_OF_THE_SPA = "<app-root>";

  private static final Pattern MAIN_SCRIPT = Pattern.compile("main-[\\w-]+\\.js");

  private final MockMvc mockMvc;

  SpaConfigTest(final WebApplicationContext context) {
    this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
  }

  @ParameterizedTest
  @ValueSource(strings = {"/index.html", "/trips", "/trips/1"})
  void the_page_and_the_routes_of_the_spa_get_the_page(final String path) throws Exception {
    mockMvc
        .perform(get(path))
        .andExpect(status().isOk())
        .andExpect(content().string(containsString(PAGE_OF_THE_SPA)));
  }

  @Test
  void the_root_gets_the_page() throws Exception {
    // MockMvc does not follow forwards, so the body is empty here
    mockMvc.perform(get("/")).andExpect(forwardedUrl("/index.html"));
  }

  @Test
  void a_file_of_the_spa_gets_the_file() throws Exception {
    mockMvc
        .perform(get("/favicon.ico"))
        .andExpect(status().isOk())
        .andExpect(content().contentType("image/x-icon"));
  }

  @Test
  void the_browser_keeps_a_file_with_a_hash_in_its_name() throws Exception {
    mockMvc
        .perform(get("/" + nameOfTheMainScript()))
        .andExpect(status().isOk())
        .andExpect(header().string("Cache-Control", "max-age=31536000, public, immutable"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"/index.html", "/trips/1", "/favicon.ico"})
  void the_browser_does_not_keep_the_other_files(final String path) throws Exception {
    mockMvc.perform(get(path)).andExpect(header().doesNotExist("Cache-Control"));
  }

  @Test
  void a_missing_file_with_a_hash_is_not_kept() throws Exception {
    mockMvc
        .perform(get("/main-AAAAAAAA.js"))
        .andExpect(status().isNotFound())
        .andExpect(header().doesNotExist("Cache-Control"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"/logo.svg", "/media/font.woff2", "/api", "/api/v1/nothing"})
  void a_missing_file_or_a_path_of_the_api_does_not_get_the_page(final String path)
      throws Exception {
    mockMvc.perform(get(path)).andExpect(status().isNotFound());
  }

  private String nameOfTheMainScript() throws Exception {
    final var page =
        mockMvc.perform(get("/index.html")).andReturn().getResponse().getContentAsString();
    final var script = MAIN_SCRIPT.matcher(page);
    assertThat(script.find()).isTrue();
    return script.group();
  }

  @Configuration
  @EnableWebMvc
  static class WebMvc {}
}
