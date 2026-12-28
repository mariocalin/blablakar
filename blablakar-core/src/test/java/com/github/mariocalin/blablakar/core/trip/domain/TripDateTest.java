package com.github.mariocalin.blablakar.core.trip.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class TripDateTest {

  @Test
  void a_date_is_converted_to_utc() {
    final var tripDate = TripDate.from(OffsetDateTime.parse("2030-01-01T10:00:00+01:00"));

    assertThat(tripDate.value().getOffset()).isEqualTo(ZoneOffset.UTC);
    assertThat(tripDate.value().toLocalDateTime()).isEqualTo("2030-01-01T09:00:00");
  }

  @Test
  void dates_of_the_same_instant_are_equal() {
    assertThat(TripDate.from(OffsetDateTime.parse("2030-01-01T10:00:00+01:00")))
        .isEqualTo(TripDate.from(OffsetDateTime.parse("2030-01-01T09:00:00Z")));
  }

  @Test
  void the_year_can_be_9999() {
    final var lastMoment = OffsetDateTime.parse("9999-12-31T23:59:59Z");

    assertThatCode(() -> TripDate.from(lastMoment)).doesNotThrowAnyException();
  }

  @Test
  void the_year_in_utc_cannot_be_after_9999() {
    final var year10000InUtc = OffsetDateTime.parse("9999-12-31T23:30:00-01:00");

    assertThatThrownBy(() -> TripDate.from(year10000InUtc))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
