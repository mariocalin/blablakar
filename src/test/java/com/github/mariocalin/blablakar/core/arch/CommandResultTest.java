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
}
