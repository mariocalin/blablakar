package com.github.mariocalin.blablakar.core.arch;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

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

    public void handle(final Consumer<? super R> successConsumer, final Consumer<? super E> errorConsumer) {
        if (isSuccess()) {
            successConsumer.accept(successValue);
        } else {
            errorConsumer.accept(errorValue);
        }
    }

    public R getSuccessValue() {
        return Objects.requireNonNull(successValue);
    }

    public <T> CommandResult<T, E> map(final Function<? super R, ? extends T> mapper) {
        Objects.requireNonNull(mapper);
        if (isSuccess()) {
            return CommandResult.ok(mapper.apply(successValue));
        } else {
            return CommandResult.error(errorValue);
        }
    }

    public R orElseGet(final Function<? super E, ? extends R> errorMapper) {
        return isSuccess() ? successValue : errorMapper.apply(errorValue);
    }

    public R orElseThrow(final Function<E, ? extends RuntimeException> exceptionFunction) {
        if (isSuccess()) {
            return successValue;
        } else {
            throw exceptionFunction.apply(errorValue);
        }
    }

    public <T> CommandResult<T, E> flatMap(final Function<? super R, CommandResult<T, E>> mapper) {
        Objects.requireNonNull(mapper);
        if (isSuccess()) {
            return mapper.apply(successValue);
        } else {
            return CommandResult.error(errorValue);
        }
    }

}
