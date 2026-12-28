package com.github.mariocalin.blablakar.app.email;

/** Delivers the emails. There is one for each environment. */
interface EmailSender {

  void send(EmailMessage email);
}
