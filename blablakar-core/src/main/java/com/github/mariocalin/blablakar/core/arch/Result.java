package com.github.mariocalin.blablakar.core.arch;

import java.util.Objects;

/**
 * The outcome of an operation that can fail for an expected reason. Use a {@code switch} to get the
 * value, so that the compiler checks that the error is handled too.
 *
 * @param <T> type of the value when it succeeds
 * @param <E> type of the error when it fails
 */
public sealed interface Result<T, E> {

  record Ok<T, E>(T value) implements Result<T, E> {

    public Ok {
      Objects.requireNonNull(value);
    }
  }

  record Err<T, E>(E error) implements Result<T, E> {

    public Err {
      Objects.requireNonNull(error);
    }
  }

  static <T, E> Result<T, E> ok(final T value) {
    return new Ok<>(value);
  }

  static <T, E> Result<T, E> error(final E error) {
    return new Err<>(error);
  }
}
