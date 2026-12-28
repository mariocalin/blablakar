package com.github.mariocalin.blablakar.core.arch;

public interface CommandHandler<C extends Command<T, E>, T, E> {

  Result<Outcome<T>, E> handle(C command);
}
