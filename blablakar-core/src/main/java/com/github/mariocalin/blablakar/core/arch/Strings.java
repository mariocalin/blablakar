package com.github.mariocalin.blablakar.core.arch;

import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

public class Strings {

  public static void requireNotBlank(final @Nullable String value) {
    if (StringUtils.isBlank(value)) {
      throw new IllegalArgumentException("Value must be not blank " + value);
    }
  }
}
