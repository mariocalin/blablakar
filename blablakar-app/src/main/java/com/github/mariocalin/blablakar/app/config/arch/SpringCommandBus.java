package com.github.mariocalin.blablakar.app.config.arch;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.Result;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Runs each command in one transaction, so a use case stores all its changes or none. An error
 * result undoes the changes, as an exception does. The events of the command are published after the
 * commit, so nobody hears of a change that was not stored. The bus does not know who handles them:
 * {@link SpringEventDispatcher} does.
 *
 * <p>Each {@link CommandPreHandler} runs before the transaction and each {@link CommandPostHandler}
 * after it. One that fails is logged and does not change the result of the command.
 */
@Component
public class SpringCommandBus implements CommandBus {

  private static final Logger logger = LoggerFactory.getLogger(SpringCommandBus.class);

  private final Map<Class<?>, CommandHandler<?, ?, ?>> commandHandlers;
  private final TransactionOperations transaction;
  private final ApplicationEventPublisher eventPublisher;
  private final List<CommandPreHandler> preHandlers;
  private final List<CommandPostHandler> postHandlers;

  public SpringCommandBus(
      final List<CommandHandler<?, ?, ?>> commandHandlerImplementations,
      final TransactionOperations transaction,
      final ApplicationEventPublisher eventPublisher,
      final List<CommandPreHandler> preHandlers,
      final List<CommandPostHandler> postHandlers) {
    this.transaction = transaction;
    this.eventPublisher = eventPublisher;
    this.preHandlers = List.copyOf(preHandlers);
    this.postHandlers = List.copyOf(postHandlers);
    commandHandlers = new HashMap<>();
    commandHandlerImplementations.forEach(commandHandler -> {
      final Class<?> commandClass = getCommandClass(commandHandler);
      final var previousHandler = commandHandlers.put(commandClass, commandHandler);
      if (previousHandler != null) {
        throw new IllegalStateException(
            "Two handlers for the command %s: %s and %s"
                .formatted(
                    commandClass.getName(),
                    previousHandler.getClass().getName(),
                    commandHandler.getClass().getName()));
      }
    });
  }

  private Class<?> getCommandClass(final CommandHandler<?, ?, ?> handler) {
    final Class<?> commandClass =
        ResolvableType.forClass(handler.getClass()).as(CommandHandler.class).resolveGeneric(0);
    if (commandClass == null) {
      throw new IllegalStateException(
          "Command class not found for the handler: " + handler.getClass().getName());
    }
    return commandClass;
  }

  @Override
  public <T, E> Result<T, E> handle(final Command<T, E> command) {
    final Class<?> commandClass = command.getClass();
    @SuppressWarnings("unchecked")
    final CommandHandler<Command<T, E>, T, E> handler =
        (CommandHandler<Command<T, E>, T, E>) commandHandlers.get(commandClass);
    if (handler == null) {
      throw new CommandHandlerNotFoundException(
          "No handler registered for command: " + commandClass.getName());
    }

    preHandlers.forEach(preHandler -> runSafely(() -> preHandler.before(commandClass)));
    final Result<Outcome<T>, E> result = handleAndReportEnding(handler, command);

    return switch (result) {
      case Result.Ok(final var outcome) -> {
        outcome.events().forEach(eventPublisher::publishEvent);
        yield Result.ok(outcome.value());
      }
      case Result.Err(final var error) -> Result.error(error);
    };
  }

  private <T, E> Result<Outcome<T>, E> handleAndReportEnding(
      final CommandHandler<Command<T, E>, T, E> handler, final Command<T, E> command) {
    final long start = System.nanoTime();
    try {
      final Result<Outcome<T>, E> result = handleInTransaction(handler, command);
      final Duration time = timeSince(start);
      reportEnding(
          command,
          switch (result) {
            case Result.Ok<Outcome<T>, E> _ -> new CommandEnding.Done(time);
            case Result.Err(final var error) -> new CommandEnding.Rejected(time, error);
          });
      return result;
    } catch (final RuntimeException exception) {
      reportEnding(command, new CommandEnding.Failed(timeSince(start), exception));
      throw exception;
    }
  }

  private static Duration timeSince(final long start) {
    return Duration.ofNanos(System.nanoTime() - start);
  }

  private void reportEnding(final Command<?, ?> command, final CommandEnding ending) {
    postHandlers.forEach(
        postHandler -> runSafely(() -> postHandler.after(command.getClass(), ending)));
  }

  /** The changes can be stored already, so a failure here must not reach the caller. */
  private void runSafely(final Runnable action) {
    try {
      action.run();
    } catch (final RuntimeException exception) {
      logger.error("A pre-handler or post-handler of the commands failed", exception);
    }
  }

  private <T, E> Result<Outcome<T>, E> handleInTransaction(
      final CommandHandler<Command<T, E>, T, E> handler, final Command<T, E> command) {
    return transaction.execute(status -> {
      final Result<Outcome<T>, E> result = handler.handle(command);
      if (result instanceof Result.Err) {
        status.setRollbackOnly();
      }
      return result;
    });
  }

  public static class CommandHandlerNotFoundException extends RuntimeException {

    public CommandHandlerNotFoundException(final String message) {
      super(message);
    }
  }
}
