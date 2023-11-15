package com.github.mariocalin.blablakar.core.trip.application.domain;

import com.github.mariocalin.blablakar.core.trip.domain.Location;

import java.util.Random;

public class LocationMother {
    private static final Long MIN_LATITUDE = -90L;
    private static final Long MAX_LATITUDE = 90L;
    private static final Long MIN_LONGITUDE = -180L;
    private static final Long MAX_LONGITUDE = 180L;

    private static final Random random = new Random();

    public static Location create() {
        return new Location(getRandomCoordinate(MIN_LATITUDE, MAX_LATITUDE), getRandomCoordinate(MIN_LONGITUDE, MAX_LONGITUDE));
    }

    private static Long getRandomCoordinate(final Long min, final Long max) {
        return min + (long) (random.nextDouble() * (max - min + 1));
    }
}
