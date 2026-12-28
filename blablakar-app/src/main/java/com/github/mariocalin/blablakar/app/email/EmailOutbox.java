package com.github.mariocalin.blablakar.app.email;

import java.time.OffsetDateTime;

/** The way to send an email: it is stored and sent later, with retries. */
public interface EmailOutbox {

  /** It needs a transaction: the email is sent only if that transaction is committed. */
  void add(EmailMessage email, OffsetDateTime now);
}
