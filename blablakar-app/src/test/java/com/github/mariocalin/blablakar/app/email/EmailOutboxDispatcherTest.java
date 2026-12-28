package com.github.mariocalin.blablakar.app.email;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionOperations;

class EmailOutboxDispatcherTest {

  private static final Clock CLOCK =
      Clock.fixed(Instant.parse("2029-12-01T10:00:00Z"), ZoneOffset.UTC);
  private static final OffsetDateTime NOW = OffsetDateTime.now(CLOCK);
  private static final EmailMessage MESSAGE = new EmailMessage("jane@mail.com", "Subject", "Body");

  private final JdbcEmailOutboxRepository outbox = mock(JdbcEmailOutboxRepository.class);
  private final EmailSender sender = mock(EmailSender.class);
  private final EmailOutboxDispatcher dispatcher =
      new EmailOutboxDispatcher(outbox, sender, TransactionOperations.withoutTransaction(), CLOCK);

  @Test
  void a_sent_email_is_marked_as_sent() {
    final OutboxEmail email = claimedEmail(1);

    dispatcher.sendPendingEmails();

    verify(sender).send(MESSAGE);
    verify(outbox).markAsSent(email.id(), NOW);
  }

  @Test
  void an_email_that_fails_waits_for_the_next_attempt() {
    final OutboxEmail email = claimedEmail(2);
    doThrow(new IllegalStateException("No server")).when(sender).send(MESSAGE);

    dispatcher.sendPendingEmails();

    verify(outbox, never()).markAsSent(email.id(), NOW);
    verify(outbox, never()).markAsFailed(email.id());
  }

  @Test
  void an_email_that_fails_in_the_last_attempt_is_marked_as_failed() {
    final OutboxEmail email = claimedEmail(3);
    doThrow(new IllegalStateException("No server")).when(sender).send(MESSAGE);

    dispatcher.sendPendingEmails();

    verify(outbox).markAsFailed(email.id());
  }

  @Test
  void an_email_without_attempts_left_is_not_sent() {
    final OutboxEmail email = claimedEmail(4);

    dispatcher.sendPendingEmails();

    verify(sender, never()).send(any());
    verify(outbox).markAsFailed(email.id());
  }

  private OutboxEmail claimedEmail(final int attempts) {
    final var email = new OutboxEmail(UUID.randomUUID(), MESSAGE, attempts);
    when(outbox.claimNext(NOW, NOW.plusMinutes(1)))
        .thenReturn(Optional.of(email))
        .thenReturn(Optional.empty());
    return email;
  }
}
