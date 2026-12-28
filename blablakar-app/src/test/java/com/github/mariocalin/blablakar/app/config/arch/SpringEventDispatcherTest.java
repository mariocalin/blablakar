package com.github.mariocalin.blablakar.app.config.arch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.DomainEvent;
import com.github.mariocalin.blablakar.core.arch.EventHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.Result;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.transaction.support.TransactionOperations;

class SpringEventDispatcherTest {

  private final List<String> calls = new ArrayList<>();

  @Test
  void gives_the_event_to_every_handler_of_its_type() {
    final var dispatcher =
        new SpringEventDispatcher(
            List.of(new GreetedHandler("first"), new GreetedHandler("second"), new LeftHandler()));

    dispatcher.dispatch(new Greeted("Ana"));

    assertThat(calls).containsExactly("first Ana", "second Ana");
  }

  @Test
  void an_event_can_have_no_handlers() {
    final var dispatcher = new SpringEventDispatcher(List.of(new LeftHandler()));

    assertThatNoException().isThrownBy(() -> dispatcher.dispatch(new Greeted("Ana")));
    assertThat(calls).isEmpty();
  }

  @Test
  void a_handler_that_fails_does_not_stop_the_others_or_the_caller() {
    final var dispatcher =
        new SpringEventDispatcher(List.of(new FailingHandler(), new GreetedHandler("second")));

    assertThatNoException().isThrownBy(() -> dispatcher.dispatch(new Greeted("Ana")));
    assertThat(calls).containsExactly("second Ana");
  }

  @Test
  void a_handler_must_name_a_specific_event() {
    final var handlers = List.<EventHandler<?>>of(new AnyEventHandler());

    assertThatIllegalStateException()
        .isThrownBy(() -> new SpringEventDispatcher(handlers))
        .withMessageContaining(AnyEventHandler.class.getName());
  }

  @Test
  void a_handler_can_send_commands_through_the_bus_that_publishes_its_events() {
    try (var context = new AnnotationConfigApplicationContext()) {
      context.registerBean(TransactionOperations.class, TransactionOperations::withoutTransaction);
      context.register(
          SpringCommandBus.class,
          CommandLogger.class,
          SpringEventDispatcher.class,
          GreetCommandHandler.class,
          ThankCommandHandler.class,
          ThankWhenGreetedEventHandler.class);
      context.refresh();

      context.getBean(CommandBus.class).handle(new GreetCommand("Ana"));

      assertThat(context.getBean(ThankCommandHandler.class).thanked).containsExactly("Ana");
    }
  }

  private record Greeted(String name) implements DomainEvent {}

  private record Left(String name) implements DomainEvent {}

  private class GreetedHandler implements EventHandler<Greeted> {

    private final String id;

    GreetedHandler(final String id) {
      this.id = id;
    }

    @Override
    public void handle(final Greeted event) {
      calls.add(id + " " + event.name());
    }
  }

  private class LeftHandler implements EventHandler<Left> {

    @Override
    public void handle(final Left event) {
      calls.add("left " + event.name());
    }
  }

  private static class FailingHandler implements EventHandler<Greeted> {

    @Override
    public void handle(final Greeted event) {
      throw new IllegalStateException("The handler failed");
    }
  }

  private static class AnyEventHandler implements EventHandler<DomainEvent> {

    @Override
    public void handle(final DomainEvent event) {}
  }

  private record GreetCommand(String name) implements Command<String, String> {}

  private static class GreetCommandHandler implements CommandHandler<GreetCommand, String, String> {

    @Override
    public Result<Outcome<String>, String> handle(final GreetCommand command) {
      return Result.ok(Outcome.of(command.name(), new Greeted(command.name())));
    }
  }

  private record ThankCommand(String name) implements Command<String, String> {}

  private static class ThankCommandHandler implements CommandHandler<ThankCommand, String, String> {

    private final List<String> thanked = new ArrayList<>();

    @Override
    public Result<Outcome<String>, String> handle(final ThankCommand command) {
      thanked.add(command.name());
      return Result.ok(Outcome.of(command.name()));
    }
  }

  static class ThankWhenGreetedEventHandler implements EventHandler<Greeted> {

    private final CommandBus commandBus;

    ThankWhenGreetedEventHandler(final CommandBus commandBus) {
      this.commandBus = commandBus;
    }

    @Override
    public void handle(final Greeted event) {
      commandBus.handle(new ThankCommand(event.name()));
    }
  }
}
