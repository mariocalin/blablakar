package com.github.mariocalin.blablakar.utils;

import com.github.mariocalin.blablakar.core.arch.Result;
import org.assertj.core.api.AbstractObjectAssert;

public class ResultAssert<T, E> extends AbstractObjectAssert<ResultAssert<T, E>, Result<T, E>> {

  private ResultAssert(final Result<T, E> actual) {
    super(actual, ResultAssert.class);
  }

  public static <T, E> ResultAssert<T, E> assertThat(final Result<T, E> actual) {
    return new ResultAssert<>(actual);
  }

  /** Checks that the result is ok and returns its value, to make more assertions on it. */
  public T isOk() {
    isNotNull();

    return switch (actual) {
      case Result.Ok(final var value) -> value;
      case Result.Err(final var error) ->
          throw failure("Expected Result to be ok, but it is the error <%s>.", error);
    };
  }

  public ResultAssert<T, E> isError(final E expectedError) {
    isEqualTo(Result.error(expectedError));
    return this;
  }
}
