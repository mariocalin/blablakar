package com.github.mariocalin.blablakar.core.arch;

/**
 * Reacts to an event. An event can have many handlers, or none.
 *
 * @param <E> type of the event, which must be a specific one
 */
public interface EventHandler<E extends DomainEvent> {

  void handle(E event);
}
