package com.github.mariocalin.blablakar.e2e.acceptance;

import java.util.Random;

public class Model {
    private static final Random random = new Random();

    public static String randomLicensePlate() {
        final StringBuilder randomPlate = new StringBuilder();

        // Add 1 or 2 uppercase letters
        final int numLetters = random.nextInt(2) + 1;
        for (int i = 0; i < numLetters; i++) {
            final char randomLetter = (char) ('A' + random.nextInt(26));
            randomPlate.append(randomLetter);
        }

        // Add 4 digits
        for (int i = 0; i < 4; i++) {
            randomPlate.append(random.nextInt(10));
        }

        // Add 3 uppercase letters
        for (int i = 0; i < 3; i++) {
            final char randomLetter = (char) ('A' + random.nextInt(26));
            randomPlate.append(randomLetter);
        }

        return randomPlate.toString();
    }


}
