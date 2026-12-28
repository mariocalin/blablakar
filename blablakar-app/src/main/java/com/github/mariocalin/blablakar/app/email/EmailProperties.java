package com.github.mariocalin.blablakar.app.email;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * The properties {@code email.*}. They are validated when the application starts, so that it does not
 * start without a sender.
 *
 * @param from the address that sends the emails
 */
@Validated
@ConfigurationProperties("email")
record EmailProperties(@NotBlank @Email String from) {}
