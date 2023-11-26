package com.github.mariocalin.blablakar.core.vehicle.domain;

import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;

@TestInstance(PER_CLASS)
class LicensePlateTest {

    private static Stream<Arguments> validLicensePlates() {
        return Stream.of(
                Arguments.of("ES1234ACS"),
                Arguments.of("ES3403KSY")
        );
    }

    @ParameterizedTest
    @MethodSource("validLicensePlates")
    void test_valid_license_plate_numbers(final String licensePLateNumber) {
        assertThat(LicensePlate.from(licensePLateNumber)).isNotNull();
    }

}
