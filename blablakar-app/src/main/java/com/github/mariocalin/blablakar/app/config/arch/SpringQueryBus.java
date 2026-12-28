package com.github.mariocalin.blablakar.app.config.arch;

import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.arch.QueryBus;
import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionOperations;

/**
 * Runs each query in a transaction, because the repositories need one. A query of a command handler
 * uses the transaction of the command.
 */
@Component
public class SpringQueryBus implements QueryBus {

  private static final Logger logger = LoggerFactory.getLogger(SpringQueryBus.class);

  private final Map<Class<?>, QueryHandler<?, ?>> handlers;
  private final TransactionOperations transaction;

  public SpringQueryBus(
      final List<QueryHandler<?, ?>> queryHandlerImplementations,
      final TransactionOperations transaction) {
    this.transaction = transaction;
    final Map<Class<?>, QueryHandler<?, ?>> handlersByQuery = new HashMap<>();
    queryHandlerImplementations.forEach(queryHandler -> {
      final Class<?> queryClass = getQueryClass(queryHandler);
      final var previousHandler = handlersByQuery.put(queryClass, queryHandler);
      if (previousHandler != null) {
        throw new IllegalStateException(
            "Two handlers for the query %s: %s and %s"
                .formatted(
                    queryClass.getName(),
                    previousHandler.getClass().getName(),
                    queryHandler.getClass().getName()));
      }
    });
    handlers = Map.copyOf(handlersByQuery);
  }

  private Class<?> getQueryClass(final QueryHandler<?, ?> handler) {
    final Class<?> queryClass =
        ResolvableType.forClass(handler.getClass()).as(QueryHandler.class).resolveGeneric(1);
    if (queryClass == null) {
      throw new IllegalStateException(
          "Query class not found for the handler: " + handler.getClass().getName());
    }
    return queryClass;
  }

  @Override
  public <T> T handle(final Query<T> query) {
    @SuppressWarnings("unchecked")
    final QueryHandler<T, Query<T>> handler =
        (QueryHandler<T, Query<T>>) handlers.get(query.getClass());
    if (handler == null) {
      throw new QueryHandlerNotFoundException(
          "No handler registered for query: " + query.getClass().getName());
    }

    final long start = System.nanoTime();
    final T answer = transaction.execute(status -> handler.handle(query));
    logger.debug(
        "{} answered in {} ms",
        query.getClass().getSimpleName(),
        Duration.ofNanos(System.nanoTime() - start).toMillis());
    return answer;
  }

  public static class QueryHandlerNotFoundException extends RuntimeException {

    public QueryHandlerNotFoundException(final String message) {
      super(message);
    }
  }
}
