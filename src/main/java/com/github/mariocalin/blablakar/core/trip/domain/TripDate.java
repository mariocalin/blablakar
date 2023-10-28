package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.arch.ValueObject;

import java.time.LocalDateTime;

public class TripDate extends ValueObject<LocalDateTime> {

    protected TripDate(LocalDateTime value) {
        super(value);
    }
}
