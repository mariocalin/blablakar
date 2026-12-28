package com.github.mariocalin.blablakar.app.email;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.app.shared.persistence.RepositoryTest;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionOperations;

/** It runs without a transaction, because claims of two transactions are compared. */
@RepositoryTest
@Import(JdbcEmailOutboxRepository.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class JdbcEmailOutboxRepositoryIT {

  private static final OffsetDateTime NOW = OffsetDateTime.parse("2029-12-01T10:00:00Z");

  @Autowired private JdbcEmailOutboxRepository outbox;
  @Autowired private JdbcClient jdbcClient;
  @Autowired private TransactionOperations transaction;

  @AfterEach
  void deleteData() {
    jdbcClient.sql("DELETE FROM email_outbox").update();
  }

  @Test
  void the_email_that_has_waited_the_longest_is_claimed_first() {
    add("second@mail.com", NOW.minusMinutes(1));
    add("first@mail.com", NOW.minusMinutes(2));

    assertThat(claim(NOW))
        .hasValueSatisfying(email -> {
          assertThat(email.message())
              .isEqualTo(new EmailMessage("first@mail.com", "Subject", "Body"));
          assertThat(email.attempts()).isOne();
        });
  }

  @Test
  void a_claimed_email_is_hidden_until_the_claim_ends() {
    add("jane@mail.com", NOW);
    claim(NOW);

    assertThat(claim(NOW.plusSeconds(59))).isEmpty();
    assertThat(claim(NOW.plusMinutes(1)))
        .hasValueSatisfying(email -> assertThat(email.attempts()).isEqualTo(2));
  }

  @Test
  void sent_and_failed_emails_are_not_claimed_again() {
    add("sent@mail.com", NOW);
    add("failed@mail.com", NOW);
    final var first = claim(NOW).orElseThrow();
    final var second = claim(NOW).orElseThrow();
    transaction.executeWithoutResult(status -> {
      outbox.markAsSent(first.id(), NOW);
      outbox.markAsFailed(second.id());
    });

    assertThat(claim(NOW.plusDays(1))).isEmpty();
  }

  @Test
  void two_instances_that_claim_at_the_same_time_get_different_emails() {
    add("first@mail.com", NOW.minusMinutes(2));
    add("second@mail.com", NOW.minusMinutes(1));

    try (var otherInstance = Executors.newSingleThreadExecutor()) {
      transaction.executeWithoutResult(status -> {
        final var mine = outbox.claimNext(NOW, NOW.plusMinutes(1)).orElseThrow();

        // The first claim is not committed yet, so its row is still locked
        final var theirs = otherInstance.submit(() -> claim(NOW));

        assertThat(theirs)
            .succeedsWithin(10, TimeUnit.SECONDS)
            .satisfies(email ->
                assertThat(email)
                    .hasValueSatisfying(
                        claimed -> assertThat(claimed.id()).isNotEqualTo(mine.id())));
      });
    }
  }

  private void add(final String recipient, final OffsetDateTime date) {
    transaction.executeWithoutResult(
        status -> outbox.add(new EmailMessage(recipient, "Subject", "Body"), date));
  }

  private Optional<OutboxEmail> claim(final OffsetDateTime now) {
    return transaction.execute(status -> outbox.claimNext(now, now.plusMinutes(1)));
  }
}
