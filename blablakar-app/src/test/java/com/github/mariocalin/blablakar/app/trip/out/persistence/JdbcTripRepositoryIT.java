package com.github.mariocalin.blablakar.app.trip.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.mariocalin.blablakar.app.shared.persistence.RepositoryTest;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.RequestSeatError;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeats;
import com.github.mariocalin.blablakar.core.trip.domain.TripStatus;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.time.OffsetDateTime;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.jdbc.core.simple.JdbcClient;

@RepositoryTest
@Import(JdbcTripRepository.class)
class JdbcTripRepositoryIT {

  private static final UserId OWNER_ID = UserId.generate();
  private static final OffsetDateTime REQUEST_DATE = OffsetDateTime.parse("2029-12-01T10:00:00Z");

  @Autowired private JdbcTripRepository sut;
  @Autowired private JdbcAggregateOperations jdbc;
  @Autowired private JdbcClient jdbcClient;

  @BeforeEach
  void createOwner() {
    jdbcClient
        .sql("INSERT INTO users (id, email, username, password) VALUES (?, ?, ?, ?)")
        .params(OWNER_ID.value(), "jane@mail.com", "janedoe", "hash")
        .update();
  }

  @Test
  void a_created_trip_is_stored() {
    final Trip trip = tripOn("2030-01-01T10:00:00+01:00");

    sut.create(trip);

    assertThat(jdbc.findById(trip.tripId().value(), TripRow.class)).isEqualTo(TripRow.from(trip));
  }

  @Test
  void a_stored_trip_is_found() {
    final Trip trip = tripOn("2030-01-01T10:00:00Z");
    sut.create(trip);

    assertThat(sut.find(trip.tripId())).contains(trip);
  }

  @Test
  void a_trip_that_does_not_exist_is_not_found() {
    assertThat(sut.find(TripId.generate())).isEmpty();
  }

  @Test
  void the_date_of_a_trip_is_stored_in_utc() {
    final Trip trip = tripOn("2030-01-01T10:00:00+01:00");

    sut.create(trip);

    assertThat(storedDateOf(trip)).isEqualTo("2030-01-01 09:00:00.000000");
  }

  @Test
  void a_date_that_the_clock_skips_in_other_time_zones_does_not_change() {
    // In Madrid, the clock goes from 02:00 to 03:00 on that day
    final Trip trip = tripOn("2030-03-31T02:30:00Z");

    sut.create(trip);

    assertThat(storedDateOf(trip)).isEqualTo("2030-03-31 02:30:00.000000");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "seats = 0",
        "origin_latitude = 90.1",
        "origin_longitude = -180.1",
        "destination_latitude = -90.1",
        "destination_longitude = 180.1",
        "status = 'UNKNOWN'"
      })
  void the_database_rejects_a_wrong_value(final String change) {
    sut.create(tripOn("2030-01-01T10:00:00Z"));

    assertThatThrownBy(() -> jdbcClient.sql("UPDATE trips SET " + change).update())
        .isInstanceOf(DataIntegrityViolationException.class)
        .hasMessageContaining("ck_trips_");
  }

  @Test
  void a_seat_request_is_stored_in_the_trip() {
    final Trip trip = tripOn("2030-01-01T10:00:00Z");
    sut.create(trip);
    final UserId user = createUser("john");

    final var result =
        sut.update(trip.tripId(), found -> found.requestForASeat(user, REQUEST_DATE));

    final Trip stored = storedTrip(trip.tripId());
    assertThat(stored.seatRequestOf(user)).isPresent();
    assertThat(result).contains(Result.ok(stored));
  }

  @Test
  void a_rejected_change_is_not_stored() {
    final Trip trip = tripOn("2030-01-01T10:00:00Z");
    sut.create(trip);

    final var result =
        sut.update(trip.tripId(), found -> found.requestForASeat(OWNER_ID, REQUEST_DATE));

    assertThat(result).contains(Result.error(RequestSeatError.OWNER_CANNOT_REQUEST));
    assertThat(storedTrip(trip.tripId())).isEqualTo(trip);
  }

  @Test
  void a_trip_that_does_not_exist_is_not_changed() {
    final var result =
        sut.update(TripId.generate(), found -> found.requestForASeat(OWNER_ID, REQUEST_DATE));

    assertThat(result).isEmpty();
  }

  private Trip storedTrip(final TripId tripId) {
    return jdbc.findById(tripId.value(), TripRow.class).toTrip();
  }

  private UserId createUser(final String username) {
    final UserId userId = UserId.generate();
    jdbcClient
        .sql("INSERT INTO users (id, email, username, password) VALUES (?, ?, ?, ?)")
        .params(userId.value(), username + "@mail.com", username, "hash")
        .update();
    return userId;
  }

  private String storedDateOf(final Trip trip) {
    return jdbcClient
        .sql("SELECT CAST(date AS CHAR) FROM trips WHERE id = ?")
        .param(trip.tripId().value())
        .query(String.class)
        .single();
  }

  private static Trip tripOn(final String date) {
    return new Trip(
        TripId.generate(),
        OWNER_ID,
        VehicleId.generate(),
        TripName.from("Murcia - Madrid"),
        TripDate.from(OffsetDateTime.parse(date)),
        new Location(38.0053, -1.1573),
        new Location(40.4194, -3.6926),
        new TripSeats(4, Set.of()),
        TripStatus.PENDING);
  }
}
