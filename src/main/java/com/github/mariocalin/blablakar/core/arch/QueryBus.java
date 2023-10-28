package com.github.mariocalin.blablakar.core.arch;

public interface QueryBus {

    <T> T handle(Query<T> query);

}
