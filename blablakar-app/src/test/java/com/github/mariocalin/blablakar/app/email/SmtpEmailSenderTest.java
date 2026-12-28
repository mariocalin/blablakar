package com.github.mariocalin.blablakar.app.email;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.mail.SendFailedException;
import java.net.ConnectException;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;

class SmtpEmailSenderTest {

  private static final EmailMessage EMAIL = new EmailMessage("jane@mail.com", "Subject", "Body");

  private final MailSender mailSender = mock(MailSender.class);
  private final SmtpEmailSender sender =
      new SmtpEmailSender(mailSender, new EmailProperties("no-reply@blablakar.test"));

  @Test
  void the_email_is_sent_from_the_configured_address() {
    final var expected = new SimpleMailMessage();
    expected.setFrom("no-reply@blablakar.test");
    expected.setTo("jane@mail.com");
    expected.setSubject("Subject");
    expected.setText("Body");

    sender.send(EMAIL);

    verify(mailSender).send(expected);
  }

  @Test
  void the_error_of_a_rejected_email_does_not_show_its_address() {
    final var rejection = new SendFailedException("550 <jane@mail.com>: unknown user");
    doThrow(new MailSendException(Map.of(EMAIL, rejection)))
        .when(mailSender)
        .send(any(SimpleMailMessage.class));

    assertThatThrownBy(() -> sender.send(EMAIL))
        .hasMessage("The email was not sent: SendFailedException")
        .hasNoCause();
  }

  @Test
  void the_error_of_a_server_that_is_down_says_the_reason() {
    doThrow(new MailSendException("No connection", new ConnectException("Connection refused")))
        .when(mailSender)
        .send(any(SimpleMailMessage.class));

    assertThatThrownBy(() -> sender.send(EMAIL))
        .hasMessage("The email was not sent: ConnectException");
  }
}
