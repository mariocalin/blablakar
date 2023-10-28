package com.github.mariocalin.blablakar.config.arch;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.CommandResult;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@SuppressWarnings("unchecked")
public class SpringCommandBus implements CommandBus {

  private final Map<Class<? extends Command>, CommandHandler<?, ?, ?>> commandHandlers;

  @Autowired
  public SpringCommandBus(final List<CommandHandler> commandHandlerImplementations) {
    commandHandlers = new HashMap<>();
    commandHandlerImplementations.forEach(commandHandler -> {
      final Class<? extends Command> commandClass = getCommandClass(commandHandler);
      commandHandlers.put(commandClass, commandHandler);
    });
  }

  private Class<? extends Command> getCommandClass(final CommandHandler handler) {
    final Type commandInterface = ((ParameterizedType) handler.getClass().getGenericInterfaces()[0]).getActualTypeArguments()[0];
    return (Class<? extends Command>) getClass(commandInterface.getTypeName());
  }

  private Class<?> getClass(final String name) {
    try {
      return Class.forName(name);
    } catch (final Exception e) {
      return null;
    }
  }

  @Override
  public <T, E> CommandResult<T, E> handle(final Command command) {
    final Class<? extends Command> commandClass = command.getClass();
    final CommandHandler<Command, T, E> handler = (CommandHandler<Command, T, E>) commandHandlers.get(commandClass);
    if (handler == null) {
      throw new CommandHandlerNotFoundException("No handler registered for command: " + commandClass.getName());
    }

    try {
      return handler.handle(command);
    } catch (final Exception e) {
      throw new CommandHandlingException("An error occurred while handling the command: " + e.getMessage(), e);
    }
  }

  public static class CommandHandlerNotFoundException extends RuntimeException {

    public CommandHandlerNotFoundException(final String message) {
      super(message);
    }
  }

  public static class CommandHandlingException extends RuntimeException {

    public CommandHandlingException(final String message, final Throwable cause) {
      super(message, cause);
    }
  }
}
