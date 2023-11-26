package com.github.mariocalin.blablakar.utils;


import com.github.mariocalin.blablakar.core.arch.CommandResult;
import org.assertj.core.api.AbstractObjectAssert;

public class CommandResultAssert<R, E> extends AbstractObjectAssert<CommandResultAssert<R, E>, CommandResult<R, E>> {

    public CommandResultAssert(final CommandResult<R, E> actual) {
        super(actual, CommandResultAssert.class);
    }

    public static <R, E> CommandResultAssert<R, E> assertThat(final CommandResult<R, E> actual) {
        return new CommandResultAssert<>(actual);
    }

    public CommandResultAssert<R, E> isSuccess() {
        isNotNull();

        if (!actual.isSuccess()) {
            failWithMessage("Expected CommandResult to be success, but it is an error.");
        }

        return this;
    }

    public CommandResultAssert<R, E> isError(final E expectedError) {
        isNotNull();

        if (!actual.isError()) {
            failWithMessage("Expected CommandResult to be an error, but it is success.");
        }

        if (!actual.getErrorValue().equals(expectedError)) {
            failWithMessage("Expected CommandResult error to equal {" + expectedError + "}");
        }

        return this;
    }
}
