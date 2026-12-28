package com.github.mariocalin.blablakar.core.arch;

public interface CommandBus {

  <T, E> Result<T, E> handle(Command<T, E> command);
}
