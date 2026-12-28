package com.github.mariocalin.blablakar.core.user.domain;

import com.github.mariocalin.blablakar.core.arch.Strings;
import org.apache.commons.lang3.Range;

public record Username(String value) {
  private static final Range<Integer> charactersRange = Range.of(5, 24);

  public Username {
    Strings.requireNotBlank(value);

    if (!charactersRange.contains(value.length())) {
      throw new IllegalArgumentException(
          "Username must be between "
              + charactersRange.getMinimum()
              + " and "
              + charactersRange.getMaximum()
              + " characters long");
    }
  }

  public static Username from(final String value) {
    return new Username(value);
  }
}
