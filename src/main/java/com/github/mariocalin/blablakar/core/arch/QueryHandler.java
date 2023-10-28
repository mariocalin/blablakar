package com.github.mariocalin.blablakar.core.arch;

public interface QueryHandler<T, U extends Query<T>> {

    T handle(U query);
}