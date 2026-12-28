package com.github.mariocalin.blablakar.app.email;

import java.util.UUID;

/** An email of the outbox, claimed to be sent. The attempts count the current one. */
record OutboxEmail(UUID id, EmailMessage message, int attempts) {}
