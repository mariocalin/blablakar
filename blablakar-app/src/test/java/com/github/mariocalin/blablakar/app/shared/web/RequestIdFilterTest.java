package com.github.mariocalin.blablakar.app.shared.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestIdFilterTest {

  private final RequestIdFilter filter = new RequestIdFilter();
  private final List<String> ids = new ArrayList<>();

  @Test
  void each_request_has_its_own_id() throws Exception {
    final FilterChain chain = (request, response) -> ids.add(MDC.get(RequestIdFilter.REQUEST_ID));

    send(chain);
    send(chain);

    assertThat(ids).hasSize(2).doesNotContainNull().doesNotHaveDuplicates();
  }

  @Test
  void the_id_is_removed_when_the_request_fails() {
    final FilterChain failingChain =
        (request, response) -> {
          throw new ServletException("The request failed");
        };

    assertThatThrownBy(() -> send(failingChain)).isInstanceOf(ServletException.class);
    assertThat(MDC.get(RequestIdFilter.REQUEST_ID)).isNull();
  }

  private void send(final FilterChain chain) throws ServletException, IOException {
    filter.doFilter(new MockHttpServletRequest(), new MockHttpServletResponse(), chain);
  }
}
