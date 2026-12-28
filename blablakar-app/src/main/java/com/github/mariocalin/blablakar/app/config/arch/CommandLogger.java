package com.github.mariocalin.blablakar.app.config.arch;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Logs the start and the end of each command. It does not log the stack trace of an exception,
 * because the caller does.
 */
@Component
public class CommandLogger implements CommandPreHandler, CommandPostHandler {

  private static final Logger logger = LoggerFactory.getLogger(CommandLogger.class);

  @Override
  public void before(final Class<?> commandClass) {
    logger.debug("{} started", commandClass.getSimpleName());
  }

  @Override
  public void after(final Class<?> commandClass, final CommandEnding ending) {
    final String command = commandClass.getSimpleName();
    final long millis = ending.time().toMillis();
    switch (ending) {
      case CommandEnding.Done _ -> logger.info("{} done in {} ms", command, millis);
      case CommandEnding.Rejected rejected ->
          logger.info("{} rejected in {} ms: {}", command, millis, rejected.error());
      case CommandEnding.Failed failed ->
          logger.info(
              "{} failed in {} ms: {}",
              command,
              millis,
              failed.exception().getClass().getSimpleName());
    }
  }
}
