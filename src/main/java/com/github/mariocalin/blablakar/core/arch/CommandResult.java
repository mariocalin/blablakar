package com.github.mariocalin.blablakar.core.arch;

import java.util.Objects;
import java.util.Optional;

public final class CommandResult<R, E> {

    private final R successValue;

    private final E errorValue;

    private CommandResult(final R successValue, final E errorValue) {
        this.successValue = successValue;
        this.errorValue = errorValue;
    }

    public static <R, E> CommandResult<R, E> ok(final R right) {
        Objects.requireNonNull(right);

        return new CommandResult<>(right, null);
    }

    public static <R, E> CommandResult<R, E> error(final E errorValue) {
        Objects.requireNonNull(errorValue);

        return new CommandResult<>(null, errorValue);
    }

    public boolean isSuccess() {
        return Optional.ofNullable(successValue).isPresent();
    }

    public boolean isError() {
        return Optional.ofNullable(errorValue).isPresent();
    }

    public E getErrorValue() {
        return Optional.ofNullable(errorValue).orElseThrow(IllegalAccessError::new);
    }

    public R getSuccessValue() {
        return Optional.ofNullable(successValue).orElseThrow(IllegalAccessError::new);
    }

}
