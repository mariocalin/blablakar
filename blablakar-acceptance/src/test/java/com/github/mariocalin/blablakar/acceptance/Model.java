package com.github.mariocalin.blablakar.acceptance;

import java.util.Random;

public class Model {
  private static final Random random = new Random();
  private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
  private static final String DIGITS = "0123456789";
  private static final String CONSONANTS = "BCDFGHJKLMNPQRSTVWXYZ";

  public static String randomLicensePlate() {
    final StringBuilder randomPlate = new StringBuilder();

    appendRandomCharacters(randomPlate, LETTERS, 2);
    appendRandomCharacters(randomPlate, DIGITS, 4);
    appendRandomCharacters(randomPlate, CONSONANTS, 3);

    return randomPlate.toString();
  }

  private static void appendRandomCharacters(
      final StringBuilder plate, final String characters, final int count) {
    for (int i = 0; i < count; i++) {
      plate.append(characters.charAt(random.nextInt(characters.length())));
    }
  }
}
