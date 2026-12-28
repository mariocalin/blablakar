package com.github.mariocalin.blablakar.app.email;

import org.apache.commons.lang3.exception.ExceptionUtils;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.mail.MailException;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Component;

/** Sends the emails to the SMTP server of {@code spring.mail.*}. */
@Component
@EnableConfigurationProperties(EmailProperties.class)
class SmtpEmailSender implements EmailSender {

  private final MailSender mailSender;
  private final EmailProperties properties;

  SmtpEmailSender(final MailSender mailSender, final EmailProperties properties) {
    this.mailSender = mailSender;
    this.properties = properties;
  }

  @Override
  public void send(final EmailMessage email) {
    final var message = new SimpleMailMessage();
    message.setFrom(properties.from());
    message.setTo(email.to());
    message.setSubject(email.subject());
    message.setText(email.body());

    try {
      mailSender.send(message);
    } catch (final MailException exception) {
      // Without the cause: the answer of the server can have the address, which must not be logged
      throw new IllegalStateException(
          "The email was not sent: " + reasonOf(exception).getClass().getSimpleName());
    }
  }

  private static Throwable reasonOf(final MailException exception) {
    // Spring keeps the rejection of a message apart, not as the cause
    if (exception instanceof final MailSendException sendException
        && sendException.getMessageExceptions().length > 0) {
      return ExceptionUtils.getRootCause(sendException.getMessageExceptions()[0]);
    }
    return ExceptionUtils.getRootCause(exception);
  }
}
