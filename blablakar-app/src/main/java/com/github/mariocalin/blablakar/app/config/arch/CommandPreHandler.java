package com.github.mariocalin.blablakar.app.config.arch;

/**
 * Runs before the handler of every command, and before its transaction. It only observes: it cannot
 * stop the command, and it gets its class instead of its content, which can have personal data.
 *
 * <p>Each bean of this type is used, in the order of {@code @Order}.
 */
public interface CommandPreHandler {

  void before(Class<?> commandClass);
}
