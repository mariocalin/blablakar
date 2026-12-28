package com.github.mariocalin.blablakar.app.config.arch;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.arch.Traced;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Adds a span to the trace for each command, and lets {@link SpringCommandBus} do the work. The span
 * also covers the events of the command, so the commands that they cause are its children.
 *
 * <p>It only shows the data that has {@link Traced}.
 */
@Primary
@Component
public class TracingCommandBus implements CommandBus {

  private final SpringCommandBus commandBus;
  private final Tracer tracer;

  public TracingCommandBus(final SpringCommandBus commandBus, final Tracer tracer) {
    this.commandBus = commandBus;
    this.tracer = tracer;
  }

  @Override
  public <T, E> Result<T, E> handle(final Command<T, E> command) {
    final Span span = tracer.nextSpan().name(command.getClass().getSimpleName()).start();
    try (var _ = tracer.withSpan(span)) {
      TracedComponents.of(command).forEach((name, value) -> span.tag("command." + name, value));
      final Result<T, E> result = commandBus.handle(command);
      describe(result, span);
      return result;
    } catch (final RuntimeException exception) {
      span.tag("ending", "failed");
      span.error(exception);
      throw exception;
    } finally {
      span.end();
    }
  }

  /** A rejected command is an expected ending, so its span is not an error. */
  private static void describe(final Result<?, ?> result, final Span span) {
    switch (result) {
      case Result.Ok(final var value) -> {
        span.tag("ending", "done");
        TracedComponents.of(value).forEach((name, text) -> span.tag("result." + name, text));
      }
      case Result.Err(final var error) -> {
        span.tag("ending", "rejected");
        span.tag("rejection", error.toString());
      }
    }
  }
}
