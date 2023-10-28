package com.github.mariocalin.blablakar.core.vehicle.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

public class LicensePlate extends ValueObject<String> {

    private static final String regex = "^[A-Z]{1,2}[0-9]{4}[A-Z]{3}$";

    private LicensePlate(final String value) {
        super(value);
    }

    public static LicensePlate from(@NonNull final String value) {
        Strings.requireNotBlank(value);
        if (!value.matches(regex)) {
            throw new IllegalArgumentException("License plate " + value + " value must match " + regex);
        }

        return new LicensePlate(value);
    }


}
