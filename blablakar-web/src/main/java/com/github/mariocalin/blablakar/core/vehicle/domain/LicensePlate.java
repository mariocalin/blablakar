package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import org.springframework.lang.NonNull;

public record LicensePlate(@NonNull String value) {
    private static final String regex = "^[A-Z]{1,2}[0-9]{4}[A-Z]{3}$";

    public LicensePlate {
        Strings.requireNotBlank(value);
        if (!value.matches(regex)) {
            throw new IllegalArgumentException("License plate " + value + " value must match " + regex);
        }
    }

    public static LicensePlate from(@NonNull final String value) {
        return new LicensePlate(value);
    }
}