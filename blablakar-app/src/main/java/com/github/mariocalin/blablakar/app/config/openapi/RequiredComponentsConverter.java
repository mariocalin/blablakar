package com.github.mariocalin.blablakar.app.config.openapi;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverter;
import io.swagger.v3.core.converter.ModelConverterContext;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.media.Schema;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Iterator;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Marks as required every component of our records that is not {@link Nullable}, as NullAway reads
 * them. Without it, the clients would see every field as optional.
 */
@Component
class RequiredComponentsConverter implements ModelConverter {

  private static final String OUR_PACKAGES = "com.github.mariocalin.blablakar.";

  @Override
  public @Nullable Schema<?> resolve(
      final AnnotatedType type,
      final ModelConverterContext context,
      final Iterator<ModelConverter> chain) {
    if (!chain.hasNext()) {
      return null;
    }

    final Schema<?> schema = chain.next().resolve(type, context, chain);
    final Class<?> javaClass = Json.mapper().constructType(type.getType()).getRawClass();
    if (schema != null && isOurRecord(javaClass)) {
      addRequiredComponents(definitionOf(schema, context), javaClass);
    }
    return schema;
  }

  private static boolean isOurRecord(final Class<?> javaClass) {
    return javaClass.isRecord() && javaClass.getName().startsWith(OUR_PACKAGES);
  }

  /** A record inside another one is only a reference to its definition. */
  private static @Nullable Schema<?> definitionOf(
      final Schema<?> schema, final ModelConverterContext context) {
    final String reference = schema.get$ref();
    if (reference == null) {
      return schema;
    }
    return context.getDefinedModels().get(reference.substring(reference.lastIndexOf('/') + 1));
  }

  private static void addRequiredComponents(
      final @Nullable Schema<?> definition, final Class<?> javaClass) {
    if (definition == null) {
      return;
    }
    Arrays.stream(javaClass.getRecordComponents())
        .filter(component -> !component.getAnnotatedType().isAnnotationPresent(Nullable.class))
        .map(RequiredComponentsConverter::jsonNameOf)
        .forEach(definition::addRequiredItem);
  }

  private static String jsonNameOf(final RecordComponent component) {
    final JsonProperty property = component.getAccessor().getAnnotation(JsonProperty.class);
    return property == null ? component.getName() : property.value();
  }
}
