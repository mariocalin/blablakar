package com.github.mariocalin.blablakar.core.arch;

import static java.util.Objects.requireNonNull;

import java.util.List;

/**
 * What a command handler gives to the bus when it succeeds: the value for the caller, and the events
 * to publish when the changes are stored.
 *
 * @param <T> type of the value
 */
public record Outcome<T>(T value, List<DomainEvent> events) {

  public Outcome {
    requireNonNull(value, "value must not be null");
    events = List.copyOf(events);
  }

  public static <T> Outcome<T> of(final T value, final DomainEvent... events) {
    return new Outcome<>(value, List.of(events));
  }
}
