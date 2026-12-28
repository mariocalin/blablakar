package com.github.mariocalin.blablakar.app.config.arch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.transaction.support.TransactionOperations.withoutTransaction;

import com.github.mariocalin.blablakar.app.config.arch.SpringQueryBus.QueryHandlerNotFoundException;
import com.github.mariocalin.blablakar.core.arch.Query;
import com.github.mariocalin.blablakar.core.arch.QueryHandler;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class SpringQueryBusTest {

  private final SpringQueryBus bus = busWith(new GreetQueryHandler(), new CountQueryHandler());

  @Test
  void sends_the_query_to_its_handler() {
    assertThat(bus.handle(new GreetQuery("Ana"))).isEqualTo("Hello Ana");
    assertThat(bus.handle(new CountQuery("Ana"))).isEqualTo(3);
  }

  @Test
  void finds_the_query_of_a_handler_with_several_interfaces() {
    final var busWithSeveralInterfaces = busWith(new GreetQueryHandlerWithSeveralInterfaces());

    assertThat(busWithSeveralInterfaces.handle(new GreetQuery("Ana"))).isEqualTo("Hello Ana");
  }

  @Test
  void finds_the_query_of_a_handler_that_extends_a_base_class() {
    final var busWithBaseClass = busWith(new GreetQueryHandlerWithBaseClass());

    assertThat(busWithBaseClass.handle(new GreetQuery("Ana"))).isEqualTo("Hello Ana");
  }

  @Test
  void fails_when_no_handler_is_registered_for_the_query() {
    final var emptyBus = busWith();

    assertThatThrownBy(() -> emptyBus.handle(new GreetQuery("Ana")))
        .isInstanceOf(QueryHandlerNotFoundException.class)
        .hasMessageContaining(GreetQuery.class.getName());
  }

  @Test
  void there_can_be_only_one_handler_for_each_query() {
    final var handlers =
        List.<QueryHandler<?, ?>>of(new GreetQueryHandler(), new FailingGreetQueryHandler());

    assertThatIllegalStateException()
        .isThrownBy(() -> new SpringQueryBus(handlers, withoutTransaction()))
        .withMessageContaining(GreetQuery.class.getName());
  }

  @Test
  void lets_the_exception_of_the_handler_through() {
    final var failingBus = busWith(new FailingGreetQueryHandler());

    assertThatThrownBy(() -> failingBus.handle(new GreetQuery("Ana")))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("The handler failed");
  }

  private static SpringQueryBus busWith(final QueryHandler<?, ?>... handlers) {
    return new SpringQueryBus(List.of(handlers), withoutTransaction());
  }

  private record GreetQuery(String name) implements Query<String> {}

  private static class GreetQueryHandler implements QueryHandler<String, GreetQuery> {

    @Override
    public String handle(final GreetQuery query) {
      return "Hello " + query.name();
    }
  }

  private static class FailingGreetQueryHandler implements QueryHandler<String, GreetQuery> {

    @Override
    public String handle(final GreetQuery query) {
      throw new IllegalStateException("The handler failed");
    }
  }

  private static class GreetQueryHandlerWithSeveralInterfaces
      implements Supplier<Integer>, QueryHandler<String, GreetQuery> {

    @Override
    public Integer get() {
      return 0;
    }

    @Override
    public String handle(final GreetQuery query) {
      return "Hello " + query.name();
    }
  }

  private abstract static class BaseQueryHandler<T, U extends Query<T>>
      implements QueryHandler<T, U> {}

  private static class GreetQueryHandlerWithBaseClass extends BaseQueryHandler<String, GreetQuery> {

    @Override
    public String handle(final GreetQuery query) {
      return "Hello " + query.name();
    }
  }

  private record CountQuery(String text) implements Query<Integer> {}

  private static class CountQueryHandler implements QueryHandler<Integer, CountQuery> {

    @Override
    public Integer handle(final CountQuery query) {
      return query.text().length();
    }
  }
}
