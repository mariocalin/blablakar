package com.github.mariocalin.blablakar.core.arch;

import static org.apache.commons.lang3.builder.ToStringStyle.JSON_STYLE;

import java.util.Objects;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.lang.NonNull;

public abstract class ValueObject<T> {

  public final T value;

  protected ValueObject(@NonNull final T value) {
    this.value = Objects.requireNonNull(value, "Value must not be null");
  }

  @Override
  public boolean equals(final Object o) {
    if (this == o) {
      return true;
    }

    if (o == null || getClass() != o.getClass()) {
      return false;
    }

    final ValueObject<?> that = (ValueObject<?>) o;

    return new EqualsBuilder().append(value, that.value).isEquals();
  }

  @Override
  public int hashCode() {
    return new HashCodeBuilder(17, 37).append(value).toHashCode();
  }

  @Override
  public String toString() {
    return new ToStringBuilder(this, JSON_STYLE).append("value", value).toString();
  }
}
