package com.github.mariocalin.blablakar.app.config.arch;

import com.github.mariocalin.blablakar.core.arch.DomainEvent;
import com.github.mariocalin.blablakar.core.arch.EventHandler;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;

/**
 * Gives each event that the command bus publishes to its handlers, one after the other and in the
 * same thread. A handler that fails does not stop the others or the caller, because the event has
 * already happened.
 */
@Component
public class SpringEventDispatcher {

  private static final Logger logger = LoggerFactory.getLogger(SpringEventDispatcher.class);

  private final Map<Class<?>, List<EventHandler<?>>> handlers;

  public SpringEventDispatcher(final List<EventHandler<?>> eventHandlerImplementations) {
    handlers = new HashMap<>();
    eventHandlerImplementations.forEach(eventHandler ->
        handlers
            .computeIfAbsent(getEventClass(eventHandler), eventClass -> new ArrayList<>())
            .add(eventHandler));
  }

  /** An interface, such as {@code DomainEvent}, is not the class of any event: it would never match. */
  private Class<?> getEventClass(final EventHandler<?> handler) {
    final Class<?> eventClass =
        ResolvableType.forClass(handler.getClass()).as(EventHandler.class).resolveGeneric(0);
    if (eventClass == null || eventClass.isInterface()) {
      throw new IllegalStateException(
          "Event class not found for the handler: " + handler.getClass().getName());
    }
    return eventClass;
  }

  @EventListener
  public void dispatch(final DomainEvent event) {
    handlers
        .getOrDefault(event.getClass(), List.of())
        .forEach(handler -> {
          @SuppressWarnings("unchecked")
          final var eventHandler = (EventHandler<DomainEvent>) handler;
          handleSafely(eventHandler, event);
        });
  }

  private void handleSafely(final EventHandler<DomainEvent> handler, final DomainEvent event) {
    try {
      handler.handle(event);
    } catch (final RuntimeException exception) {
      logger.error(
          "{} failed to handle the event {}",
          handler.getClass().getName(),
          event.getClass().getName(),
          exception);
    }
  }
}
