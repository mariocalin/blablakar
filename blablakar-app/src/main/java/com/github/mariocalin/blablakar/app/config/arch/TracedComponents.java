package com.github.mariocalin.blablakar.app.config.arch;

import com.github.mariocalin.blablakar.core.arch.Traced;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.util.ReflectionUtils;

/** Reads the components of a record that have {@link Traced}. */
final class TracedComponents {

  private TracedComponents() {}

  /** The names and the values of the components. It leaves out the ones without a value. */
  static Map<String, String> of(final Object object) {
    final Map<String, String> values = new LinkedHashMap<>();
    if (object instanceof final Record tracedRecord) {
      Arrays.stream(tracedRecord.getClass().getRecordComponents())
          .filter(component -> component.isAnnotationPresent(Traced.class))
          .forEach(component -> {
            final Object value = valueOf(component, tracedRecord);
            if (value != null) {
              values.put(component.getName(), textOf(value));
            }
          });
    }
    return values;
  }

  /** A value object, such as {@code TripId}, is a record with one component: its text is enough. */
  private static String textOf(final Object value) {
    if (value instanceof final Record valueObject) {
      final RecordComponent[] components = valueObject.getClass().getRecordComponents();
      if (components.length == 1) {
        return String.valueOf(valueOf(components[0], valueObject));
      }
    }
    return value.toString();
  }

  private static @Nullable Object valueOf(final RecordComponent component, final Record owner) {
    ReflectionUtils.makeAccessible(component.getAccessor());
    return ReflectionUtils.invokeMethod(component.getAccessor(), owner);
  }
}
