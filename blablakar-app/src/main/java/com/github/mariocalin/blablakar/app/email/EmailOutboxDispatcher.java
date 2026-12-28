package com.github.mariocalin.blablakar.app.email;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Sends the emails of the outbox, one at a time. Each instance of the application has one. The email
 * is sent without a transaction, so a slow server does not hold a database connection. An email can
 * be sent twice if the application stops before it is marked as sent.
 */
@Component
class EmailOutboxDispatcher {

  static final int MAX_ATTEMPTS = 3;

  /**
   * The time that a claimed email is hidden, which is also the wait before the next attempt. A sender
   * must give up well before, or another instance sends the email too.
   */
  static final Duration CLAIM_DURATION = Duration.ofMinutes(1);

  private static final Logger logger = LoggerFactory.getLogger(EmailOutboxDispatcher.class);

  private final JdbcEmailOutboxRepository outbox;
  private final EmailSender sender;
  private final TransactionOperations transaction;
  private final Clock clock;

  EmailOutboxDispatcher(
      final JdbcEmailOutboxRepository outbox,
      final EmailSender sender,
      final TransactionOperations transaction,
      final Clock clock) {
    this.outbox = outbox;
    this.sender = sender;
    this.transaction = transaction;
    this.clock = clock;
  }

  @Scheduled(fixedDelayString = "${email.dispatch-delay}")
  void sendPendingEmails() {
    Optional<OutboxEmail> email = claimNext();
    while (email.isPresent()) {
      send(email.get());
      email = claimNext();
    }
  }

  private Optional<OutboxEmail> claimNext() {
    return transaction.execute(status -> {
      final var now = OffsetDateTime.now(clock);
      return outbox.claimNext(now, now.plus(CLAIM_DURATION));
    });
  }

  private void send(final OutboxEmail email) {
    // The application stopped during the last attempt, so it was not marked
    if (email.attempts() > MAX_ATTEMPTS) {
      markAsFailed(email);
      return;
    }

    try {
      sender.send(email.message());
    } catch (final RuntimeException exception) {
      logger.warn(
          "Attempt {} of {} to send the email {} failed",
          email.attempts(),
          MAX_ATTEMPTS,
          email.id(),
          exception);
      if (email.attempts() == MAX_ATTEMPTS) {
        markAsFailed(email);
      }
      return;
    }

    transaction.executeWithoutResult(
        status -> outbox.markAsSent(email.id(), OffsetDateTime.now(clock)));
    logger.info("Email {} sent", email.id());
  }

  private void markAsFailed(final OutboxEmail email) {
    transaction.executeWithoutResult(status -> outbox.markAsFailed(email.id()));
    logger.error("Email {} marked as failed: it has no attempts left", email.id());
  }
}
