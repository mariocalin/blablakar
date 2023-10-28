package com.github.mariocalin.blablakar.core.arch;

public interface CommandHandler<T extends Command, R, E> {

    CommandResult<R, E> handle(T command);
}