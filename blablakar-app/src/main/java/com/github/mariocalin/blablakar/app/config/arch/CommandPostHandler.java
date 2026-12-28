package com.github.mariocalin.blablakar.app.config.arch;

/**
 * Runs after the handler of every command, when its transaction has ended and before its events are
 * published. It only observes: it cannot change how the command ended.
 *
 * <p>Each bean of this type is used, in the order of {@code @Order}.
 */
public interface CommandPostHandler {

  void after(Class<?> commandClass, CommandEnding ending);
}
