package com.github.mariocalin.blablakar.config.arch;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@SuppressWarnings("unchecked")
public class SpringQueryBus implements QueryBus {

  private final Map<Class<? extends Query<?>>, QueryHandler<?, ? extends Query<?>>> handlers;

  @Autowired
  public SpringQueryBus(final List<QueryHandler> queryHandlerImplementations) {
    handlers = new HashMap<>();
    queryHandlerImplementations.forEach(queryHandler -> {
      final Class queryClass = getQueryClass(queryHandler);
      handlers.put(queryClass, queryHandler);
    });
  }

  private Class<?> getQueryClass(final QueryHandler handler) {
    final Type commandInterface = ((ParameterizedType) handler.getClass().getGenericInterfaces()[0]).getActualTypeArguments()[1];
    return getClass(commandInterface.getTypeName());
  }

  private Class<?> getClass(final String name) {
    try {
      return Class.forName(name);
    } catch (final Exception e) {
      return null;
    }
  }

  @Override
  public <T> T handle(final Query<T> query) {
    final QueryHandler<T, Query<T>> handler = (QueryHandler<T, Query<T>>) handlers.get(query.getClass());
    if (handler == null) {
      throw new UnsupportedOperationException("No handler registered for the query: " + query.getClass());
    }
    return handler.handle(query);
  }

  public <T, U extends Query<T>> void registerHandler(final Class<U> queryClass, final QueryHandler<T, U> handler) {
    handlers.put(queryClass, handler);
  }

  public <T, U extends Query<T>> void unregisterHandler(final Class<U> queryClass) {
    handlers.remove(queryClass);
  }
}
