package com.github.mariocalin.blablakar.core.trip.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import com.github.mariocalin.blablakar.core.arch.ValueObject;
import org.springframework.lang.NonNull;

public class TripName extends ValueObject<String> {

  private TripName(final String value) {
    super(value);
  }

  public static TripName from(@NonNull final String value) {
    Strings.requireNotBlank(value);
    if (value.length() > 200) {
      throw new IllegalArgumentException("Value must not be greater than 200 characters");
    }

    return new TripName(value);
  }
}