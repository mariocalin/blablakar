package com.github.mariocalin.blablakar.app.trip.out.persistence;

import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.trip.application.TripRepository;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import org.springframework.data.jdbc.core.JdbcAggregateOperations;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Component
@Transactional(propagation = Propagation.MANDATORY)
public class JdbcTripRepository implements TripRepository {

  private final JdbcAggregateOperations jdbc;
  private final JdbcClient jdbcClient;

  public JdbcTripRepository(final JdbcAggregateOperations jdbc, final JdbcClient jdbcClient) {
    this.jdbc = jdbc;
    this.jdbcClient = jdbcClient;
  }

  @Override
  public void create(final Trip trip) {
    // Not save(): it updates the rows that already have an id
    jdbc.insert(TripRow.from(trip));
  }

  @Override
  public Optional<Trip> find(final TripId tripId) {
    return Optional.ofNullable(jdbc.findById(tripId.value(), TripRow.class)).map(TripRow::toTrip);
  }

  @Override
  public <E> Optional<Result<Trip, E>> update(
      final TripId tripId, final Function<Trip, Result<Trip, E>> change) {
    return findAndLock(tripId).map(trip -> store(change.apply(trip)));
  }

  /**
   * The lock comes first, so that the trip is read with the changes of the previous transaction. This
   * needs the isolation READ COMMITTED, because the handler has already read other data.
   */
  private Optional<Trip> findAndLock(final TripId tripId) {
    return jdbcClient
        .sql("SELECT id FROM trips WHERE id = ? FOR UPDATE")
        .param(tripId.value())
        .query(UUID.class)
        .optional()
        .map(id -> jdbc.findById(id, TripRow.class))
        .map(TripRow::toTrip);
  }

  private <E> Result<Trip, E> store(final Result<Trip, E> change) {
    if (change instanceof Result.Ok(final var trip)) {
      jdbc.update(TripRow.from(trip));
    }
    return change;
  }
}
