package com.github.mariocalin.blablakar.core.shared.web;

import java.util.Map;

public class WrongParametersException extends RuntimeException {

    private final Map<String, String> fields;

    public WrongParametersException(final String message) {
        this(message, Map.of());
    }

    public WrongParametersException(final String message, final Map<String, String> fields) {
        super(message);
        this.fields = fields;
    }


    public Map<String, String> fields() {
        return fields;
    }
}
