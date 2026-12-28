package com.github.mariocalin.blablakar.app.email;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** The emails of the outbox, in the database. */
@Component
@Transactional(propagation = Propagation.MANDATORY)
class JdbcEmailOutboxRepository implements EmailOutbox {

  private final JdbcClient jdbcClient;

  JdbcEmailOutboxRepository(final JdbcClient jdbcClient) {
    this.jdbcClient = jdbcClient;
  }

  @Override
  public void add(final EmailMessage email, final OffsetDateTime now) {
    jdbcClient
        .sql(
            """
            INSERT INTO email_outbox
              (id, recipient, subject, body, status, attempts, next_attempt_at, created_at)
            VALUES (?, ?, ?, ?, 'PENDING', 0, ?, ?)
            """)
        .params(UUID.randomUUID(), email.to(), email.subject(), email.body(), utc(now), utc(now))
        .update();
  }

  /**
   * Takes the pending email that has waited the longest, and hides it from other claims until {@code
   * claimedUntil}. It skips the emails that another transaction is claiming, so two instances never
   * get the same one.
   */
  Optional<OutboxEmail> claimNext(final OffsetDateTime now, final OffsetDateTime claimedUntil) {
    final Optional<OutboxEmail> next =
        jdbcClient
            .sql(
                """
                SELECT id, recipient, subject, body, attempts
                FROM email_outbox
                WHERE status = 'PENDING' AND next_attempt_at <= ?
                ORDER BY next_attempt_at
                LIMIT 1
                FOR UPDATE SKIP LOCKED
                """)
            .param(utc(now))
            .query((row, number) ->
                new OutboxEmail(
                    row.getObject("id", UUID.class),
                    new EmailMessage(
                        row.getString("recipient"),
                        row.getString("subject"),
                        row.getString("body")),
                    row.getInt("attempts") + 1))
            .optional();

    next.ifPresent(email ->
        jdbcClient
            .sql("UPDATE email_outbox SET attempts = ?, next_attempt_at = ? WHERE id = ?")
            .params(email.attempts(), utc(claimedUntil), email.id())
            .update());

    return next;
  }

  void markAsSent(final UUID id, final OffsetDateTime now) {
    jdbcClient
        .sql("UPDATE email_outbox SET status = 'SENT', sent_at = ? WHERE id = ?")
        .params(utc(now), id)
        .update();
  }

  /** It will not be sent again. An email that another instance has sent stays as sent. */
  void markAsFailed(final UUID id) {
    jdbcClient
        .sql("UPDATE email_outbox SET status = 'FAILED' WHERE id = ? AND status = 'PENDING'")
        .param(id)
        .update();
  }

  private static LocalDateTime utc(final OffsetDateTime date) {
    return date.withOffsetSameInstant(ZoneOffset.UTC).toLocalDateTime();
  }
}
