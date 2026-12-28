package com.github.mariocalin.blablakar.app.config.arch;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

/** Counts the commands and measures their time, by the class of the command and how it ended. */
@Component
public class CommandMetrics implements CommandPostHandler {

  static final String NAME = "blablakar.commands";
  static final String COMMAND = "command";
  static final String ENDING = "ending";

  private final MeterRegistry registry;

  public CommandMetrics(final MeterRegistry registry) {
    this.registry = registry;
  }

  @Override
  public void after(final Class<?> commandClass, final CommandEnding ending) {
    registry
        .timer(NAME, COMMAND, commandClass.getSimpleName(), ENDING, nameOf(ending))
        .record(ending.time());
  }

  /** The name is part of the metric, so it does not depend on the name of the class. */
  private static String nameOf(final CommandEnding ending) {
    return switch (ending) {
      case CommandEnding.Done _ -> "done";
      case CommandEnding.Rejected _ -> "rejected";
      case CommandEnding.Failed _ -> "failed";
    };
  }
}
