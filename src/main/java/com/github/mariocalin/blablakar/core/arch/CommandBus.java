package com.github.mariocalin.blablakar.core.arch;

public interface CommandBus {

    <T, E> CommandResult<T, E> handle(Command command);
}
