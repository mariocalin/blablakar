package com.github.mariocalin.blablakar.core.arch;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.util.AssertionErrors.fail;

class CommandResultTest {

    @Test
    void testOkResult() {
        final CommandResult<String, Integer> result = CommandResult.ok("Success");

        assertTrue(result.isSuccess());
        assertFalse(result.isError());
        assertEquals("Success", result.getSuccessValue());
    }

    @Test
    void testErrorResult() {
        final CommandResult<String, Integer> result = CommandResult.error(42);

        assertFalse(result.isSuccess());
        assertTrue(result.isError());
        assertEquals(42, result.getErrorValue());
    }

    @Test
    void testMapWithSuccess() {
        final CommandResult<String, Integer> result = CommandResult.ok("Hello");

        final CommandResult<Integer, Integer> mappedResult = result.map(String::length);

        assertTrue(mappedResult.isSuccess());
        assertEquals(5, mappedResult.getSuccessValue());
    }

    @Test
    void testMapWithError() {
        final CommandResult<String, Integer> result = CommandResult.error(42);

        final CommandResult<Integer, Integer> mappedResult = result.map(Integer::valueOf);

        assertTrue(mappedResult.isError());
        assertEquals(42, mappedResult.getErrorValue());
    }

    @Test
    void testHandleWithSuccess() {
        final CommandResult<String, Integer> result = CommandResult.ok("Success");

        result.handle(successValue -> assertEquals("Success", successValue), errorValue -> fail("Error handler should not be called"));
    }

    @Test
    void testHandleWithError() {
        final CommandResult<String, Integer> result = CommandResult.error(42);

        result.handle(successValue -> fail("Success handler should not be called"), errorValue -> assertEquals(42, errorValue));
    }

    @Test
    void testOrElseGetWithSuccess() {
        final CommandResult<String, Integer> result = CommandResult.ok("Value");

        final String orElseResult = result.orElseGet(error -> "Default " + error);

        assertTrue(result.isSuccess());
        assertEquals("Value", orElseResult);
    }

    @Test
    void testOrElseGetWithError() {
        final CommandResult<String, Integer> result = CommandResult.error(42);

        final String orElseResult = result.orElseGet(error -> "Default " + error);

        assertTrue(result.isError());
        assertEquals("Default 42", orElseResult);
    }

    @Test
    void flatMapSuccess() {
        final CommandResult<Integer, String> result = CommandResult.ok(42);

        // Mapping a success value to a new CommandResult
        final CommandResult<String, String> mappedResult = result.flatMap(value ->
                CommandResult.ok("Result: " + value));

        assertTrue(mappedResult.isSuccess());
        assertEquals("Result: 42", mappedResult.getSuccessValue());
    }

    @Test
    void flatMapError() {
        final CommandResult<Integer, String> result = CommandResult.error("Error occurred");

        // Mapping an error value should bypass the mapping and keep the error
        final CommandResult<String, String> mappedResult = result.flatMap(value ->
                CommandResult.ok("Result: " + value));

        assertTrue(mappedResult.isError());
        assertEquals("Error occurred", mappedResult.getErrorValue());
    }

    @Test
    void flatMapNullMapper() {
        final CommandResult<Integer, String> result = CommandResult.ok(42);

        // Trying to flatMap with a null mapper should throw an exception
        assertThrows(NullPointerException.class, () -> result.flatMap(null));
    }
}
