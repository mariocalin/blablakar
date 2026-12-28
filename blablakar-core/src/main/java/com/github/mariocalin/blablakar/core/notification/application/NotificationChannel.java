package com.github.mariocalin.blablakar.core.notification.application;

/** A way to reach a user, such as email. */
public interface NotificationChannel {

  void send(Recipient recipient, Notification notification);
}
