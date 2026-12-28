package com.github.mariocalin.blablakar.app.config.arch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.mariocalin.blablakar.app.shared.persistence.RepositoryTest;
import com.github.mariocalin.blablakar.app.trip.out.persistence.JdbcTripRepository;
import com.github.mariocalin.blablakar.app.user.out.persistence.JdbcUserRepository;
import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.DomainEvent;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommand;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommandHandler;
import com.github.mariocalin.blablakar.core.trip.application.command.RequestSeatCommandHandlerError;
import com.github.mariocalin.blablakar.core.trip.domain.Location;
import com.github.mariocalin.blablakar.core.trip.domain.Trip;
import com.github.mariocalin.blablakar.core.trip.domain.TripDate;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.TripName;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeatRequest;
import com.github.mariocalin.blablakar.core.trip.domain.TripSeats;
import com.github.mariocalin.blablakar.core.trip.domain.TripStatus;
import com.github.mariocalin.blablakar.core.user.application.query.UserExistsQueryHandler;
import com.github.mariocalin.blablakar.core.vehicle.domain.VehicleId;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.IllegalTransactionStateException;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * The transactions of the commands. The bus opens them, so these tests run without one and delete
 * their data instead of rolling back.
 */
@RepositoryTest
@Import({JdbcTripRepository.class, JdbcUserRepository.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class SpringCommandBusIT {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2029-12-01T10:00:00Z"), ZoneOffset.UTC);

  private final List<Object> publishedEvents = new CopyOnWriteArrayList<>();

  @Autowired private JdbcTripRepository tripRepository;
  @Autowired private JdbcUserRepository userRepository;
  @Autowired private JdbcClient jdbcClient;
  @Autowired private TransactionOperations transaction;

  @AfterEach
  void deleteData() {
    jdbcClient.sql("DELETE FROM trip_seat_requests").update();
    jdbcClient.sql("DELETE FROM trips").update();
    jdbcClient.sql("DELETE FROM users").update();
  }

  @Test
  void the_changes_of_a_successful_command_are_stored() {
    final var result = busWithStoreUserHandler().handle(new StoreUserCommand(Ending.SUCCEED));

    assertThat(result).isInstanceOf(Result.Ok.class);
    assertThat(count("users")).isOne();
  }

  @Test
  void the_changes_of_a_command_that_returns_an_error_are_undone() {
    final var result = busWithStoreUserHandler().handle(new StoreUserCommand(Ending.RETURN_ERROR));

    assertThat(result).isEqualTo(Result.error(Ending.RETURN_ERROR));
    assertThat(count("users")).isZero();
  }

  @Test
  void the_changes_of_a_command_that_throws_an_exception_are_undone() {
    final var bus = busWithStoreUserHandler();

    assertThatThrownBy(() -> bus.handle(new StoreUserCommand(Ending.THROW_EXCEPTION)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("The handler failed");
    assertThat(count("users")).isZero();
  }

  @Test
  void the_events_of_a_successful_command_are_published_after_the_commit() {
    final var result = busWithStoreUserHandler().handle(new StoreUserCommand(Ending.SUCCEED));

    assertThat(publishedEvents)
        .singleElement()
        .isInstanceOfSatisfying(
            UserStored.class, event -> assertThat(result).isEqualTo(Result.ok(event.userId())));
  }

  /** The handler reads the user before the trip is locked, and must still see the latest trip. */
  @Test
  void users_who_request_at_the_same_time_do_not_take_more_seats_than_the_trip_has()
      throws Exception {
    final var bus = busWithRequestSeatHandler();
    final TripId tripId = createTripWithSeats(4);
    final List<UserId> users =
        IntStream.range(0, 8).mapToObj(number -> createUser("user" + number)).toList();

    final var results = new ArrayList<Result<TripSeatRequest, RequestSeatCommandHandlerError>>();
    try (var executor = Executors.newFixedThreadPool(users.size())) {
      final var start = new CountDownLatch(1);
      final List<Future<Result<TripSeatRequest, RequestSeatCommandHandlerError>>> requests =
          users.stream()
              .map(user ->
                  executor.submit(() -> {
                    start.await();
                    return bus.handle(new RequestSeatCommand(tripId, user));
                  }))
              .toList();
      start.countDown();
      for (final var request : requests) {
        results.add(request.get());
      }
    }

    assertThat(results).filteredOn(Result.Ok.class::isInstance).hasSize(4);
    assertThat(results)
        .filteredOn(Result.Err.class::isInstance)
        .hasSize(4)
        .containsOnly(Result.error(RequestSeatCommandHandlerError.NO_SEATS_AVAILABLE));
    assertThat(count("trip_seat_requests")).isEqualTo(4);
  }

  @Test
  void a_repository_cannot_be_used_without_a_transaction() {
    assertThatThrownBy(() -> userRepository.findById(UserId.generate()))
        .isInstanceOf(IllegalTransactionStateException.class);
  }

  private void recordEvent(final Object event) {
    assertThat(TransactionSynchronizationManager.isActualTransactionActive())
        .as("The transaction is still open")
        .isFalse();
    publishedEvents.add(event);
  }

  private SpringCommandBus busWithStoreUserHandler() {
    return new SpringCommandBus(
        List.of(new StoreUserCommandHandler()),
        transaction,
        this::recordEvent,
        List.of(),
        List.of());
  }

  private SpringCommandBus busWithRequestSeatHandler() {
    final var queryBus =
        new SpringQueryBus(List.of(new UserExistsQueryHandler(userRepository)), transaction);
    return new SpringCommandBus(
        List.of(new RequestSeatCommandHandler(queryBus, tripRepository, CLOCK)),
        transaction,
        this::recordEvent,
        List.of(),
        List.of());
  }

  private TripId createTripWithSeats(final int seats) {
    final TripId tripId = TripId.generate();
    final Trip trip =
        new Trip(
            tripId,
            createUser("owner"),
            VehicleId.generate(),
            TripName.from("Murcia - Madrid"),
            TripDate.from(OffsetDateTime.parse("2030-01-01T10:00:00Z")),
            new Location(38.0053, -1.1573),
            new Location(40.4194, -3.6926),
            new TripSeats(seats, Set.of()),
            TripStatus.PENDING);
    transaction.executeWithoutResult(status -> tripRepository.create(trip));
    return tripId;
  }

  private UserId createUser(final String username) {
    final UserId userId = UserId.generate();
    jdbcClient
        .sql("INSERT INTO users (id, email, username, password) VALUES (?, ?, ?, ?)")
        .params(userId.value(), username + "@mail.com", username, "hash")
        .update();
    return userId;
  }

  private int count(final String table) {
    return jdbcClient.sql("SELECT COUNT(*) FROM " + table).query(Integer.class).single();
  }

  private enum Ending {
    SUCCEED,
    RETURN_ERROR,
    THROW_EXCEPTION
  }

  private record UserStored(UserId userId) implements DomainEvent {}

  private record StoreUserCommand(Ending ending) implements Command<UserId, Ending> {}

  /** Stores a user and then ends as the command says. */
  private class StoreUserCommandHandler
      implements CommandHandler<StoreUserCommand, UserId, Ending> {
    @Override
    public Result<Outcome<UserId>, Ending> handle(final StoreUserCommand command) {
      final UserId userId = createUser("janedoe");
      return switch (command.ending()) {
        case SUCCEED -> Result.ok(Outcome.of(userId, new UserStored(userId)));
        case RETURN_ERROR -> Result.error(command.ending());
        case THROW_EXCEPTION -> throw new IllegalStateException("The handler failed");
      };
    }
  }
}
