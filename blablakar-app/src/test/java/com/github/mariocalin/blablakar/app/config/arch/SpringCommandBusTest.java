package com.github.mariocalin.blablakar.app.config.arch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.transaction.support.TransactionOperations.withoutTransaction;

import com.github.mariocalin.blablakar.app.config.arch.SpringCommandBus.CommandHandlerNotFoundException;
import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.DomainEvent;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.Result;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionOperations;

class SpringCommandBusTest {

  private final List<Object> publishedEvents = new ArrayList<>();
  private final Recorder recorder = new Recorder();
  private final SpringCommandBus bus =
      busWith(new GreetCommandHandler(), new CountCommandHandler(), new FailCommandHandler());

  @Test
  void sends_the_command_to_its_handler() {
    assertThat(bus.handle(new GreetCommand("Ana"))).isEqualTo(Result.ok("Hello Ana"));
    assertThat(bus.handle(new CountCommand("Ana"))).isEqualTo(Result.ok(3));
  }

  @Test
  void returns_the_error_of_the_handler() {
    assertThat(bus.handle(new GreetCommand(""))).isEqualTo(Result.error(GreetError.EMPTY_NAME));
  }

  @Test
  void finds_the_command_of_a_handler_with_several_interfaces() {
    final var busWithSeveralInterfaces = busWith(new GreetCommandHandlerWithSeveralInterfaces());

    assertThat(busWithSeveralInterfaces.handle(new GreetCommand("Ana")))
        .isEqualTo(Result.ok("Hello Ana"));
  }

  @Test
  void finds_the_command_of_a_handler_that_extends_a_base_class() {
    final var busWithBaseClass = busWith(new GreetCommandHandlerWithBaseClass());

    assertThat(busWithBaseClass.handle(new GreetCommand("Ana"))).isEqualTo(Result.ok("Hello Ana"));
  }

  @Test
  void fails_when_no_handler_is_registered_for_the_command() {
    final var emptyBus = busWith();

    assertThatThrownBy(() -> emptyBus.handle(new GreetCommand("Ana")))
        .isInstanceOf(CommandHandlerNotFoundException.class)
        .hasMessageContaining(GreetCommand.class.getName());
  }

  @Test
  void there_can_be_only_one_handler_for_each_command() {
    final var handlers =
        List.<CommandHandler<?, ?, ?>>of(new GreetCommandHandler(), new GreetCommandHandler());

    assertThatIllegalStateException()
        .isThrownBy(() ->
            new SpringCommandBus(
                handlers, withoutTransaction(), publishedEvents::add, List.of(), List.of()))
        .withMessageContaining(GreetCommand.class.getName());
  }

  @Test
  void lets_the_exception_of_the_handler_through() {
    assertThatThrownBy(() -> bus.handle(new FailCommand()))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("The handler failed");
  }

  @Test
  void publishes_the_events_of_a_successful_command() {
    bus.handle(new GreetCommand("Ana"));

    assertThat(publishedEvents).containsExactly(new Greeted("Ana"));
  }

  @Test
  void does_not_publish_events_when_the_commit_fails() {
    final var busWithoutCommit =
        new SpringCommandBus(
            List.of(new GreetCommandHandler()),
            new FailingCommit(),
            publishedEvents::add,
            List.of(),
            List.of(recorder));

    assertThatThrownBy(() -> busWithoutCommit.handle(new GreetCommand("Ana")))
        .isInstanceOf(TransactionSystemException.class);
    assertThat(publishedEvents).isEmpty();
    assertThat(recorder.endings).singleElement().isInstanceOf(CommandEnding.Failed.class);
  }

  @Test
  void runs_the_pre_handlers_and_the_post_handlers_around_the_transaction() {
    final var steps = new ArrayList<String>();
    final var observedBus =
        new SpringCommandBus(
            List.of(new GreetCommandHandler()),
            new RecordingTransaction(steps),
            event -> steps.add("event"),
            List.of(command -> steps.add("before 1"), command -> steps.add("before 2")),
            List.of(
                (command, ending) -> steps.add("after 1"),
                (command, ending) -> steps.add("after 2")));

    observedBus.handle(new GreetCommand("Ana"));

    assertThat(steps)
        .containsExactly("before 1", "before 2", "begin", "commit", "after 1", "after 2", "event");
  }

  @Test
  void tells_the_pre_handlers_and_the_post_handlers_the_class_of_the_command() {
    bus.handle(new GreetCommand("Ana"));

    assertThat(recorder.commandClasses).containsExactly(GreetCommand.class, GreetCommand.class);
  }

  @Test
  void tells_the_post_handlers_that_the_command_is_done() {
    bus.handle(new GreetCommand("Ana"));

    assertThat(recorder.endings).singleElement().isInstanceOf(CommandEnding.Done.class);
  }

  @Test
  void tells_the_post_handlers_the_error_of_a_rejected_command() {
    bus.handle(new GreetCommand(""));

    assertThat(recorder.endings)
        .singleElement()
        .isInstanceOfSatisfying(
            CommandEnding.Rejected.class,
            rejected -> assertThat(rejected.error()).isEqualTo(GreetError.EMPTY_NAME));
  }

  @Test
  void tells_the_post_handlers_the_exception_of_a_failed_command() {
    assertThatThrownBy(() -> bus.handle(new FailCommand()))
        .isInstanceOf(IllegalStateException.class);

    assertThat(recorder.endings)
        .singleElement()
        .isInstanceOfSatisfying(
            CommandEnding.Failed.class,
            failed -> assertThat(failed.exception()).hasMessage("The handler failed"));
  }

  @Test
  void a_pre_handler_or_post_handler_that_fails_does_not_change_the_result_or_stop_the_others() {
    final var busWithFailures =
        new SpringCommandBus(
            List.of(new GreetCommandHandler()),
            withoutTransaction(),
            publishedEvents::add,
            List.of(new FailingObserver(), recorder),
            List.of(new FailingObserver(), recorder));

    assertThat(busWithFailures.handle(new GreetCommand("Ana"))).isEqualTo(Result.ok("Hello Ana"));
    assertThat(recorder.commandClasses).hasSize(2);
    assertThat(publishedEvents).containsExactly(new Greeted("Ana"));
  }

  private SpringCommandBus busWith(final CommandHandler<?, ?, ?>... handlers) {
    return new SpringCommandBus(
        List.of(handlers),
        withoutTransaction(),
        publishedEvents::add,
        List.of(recorder),
        List.of(recorder));
  }

  private static class Recorder implements CommandPreHandler, CommandPostHandler {

    private final List<Class<?>> commandClasses = new ArrayList<>();
    private final List<CommandEnding> endings = new ArrayList<>();

    @Override
    public void before(final Class<?> commandClass) {
      commandClasses.add(commandClass);
    }

    @Override
    public void after(final Class<?> commandClass, final CommandEnding ending) {
      commandClasses.add(commandClass);
      endings.add(ending);
    }
  }

  private static class FailingObserver implements CommandPreHandler, CommandPostHandler {

    @Override
    public void before(final Class<?> commandClass) {
      throw new IllegalStateException("The pre-handler failed");
    }

    @Override
    public void after(final Class<?> commandClass, final CommandEnding ending) {
      throw new IllegalStateException("The post-handler failed");
    }
  }

  private record RecordingTransaction(List<String> steps) implements TransactionOperations {

    @Override
    public <T> T execute(final TransactionCallback<T> action) {
      steps.add("begin");
      final T result = withoutTransaction().execute(action);
      steps.add("commit");
      return result;
    }
  }

  /** Runs the action, as a real transaction does, but cannot commit it. */
  private static class FailingCommit implements TransactionOperations {

    @Override
    public <T> T execute(final TransactionCallback<T> action) {
      withoutTransaction().execute(action);
      throw new TransactionSystemException("The commit failed");
    }
  }

  private enum GreetError {
    EMPTY_NAME
  }

  private record GreetCommand(String name) implements Command<String, GreetError> {}

  private record Greeted(String name) implements DomainEvent {}

  private static class GreetCommandHandler
      implements CommandHandler<GreetCommand, String, GreetError> {

    @Override
    public Result<Outcome<String>, GreetError> handle(final GreetCommand command) {
      if (command.name().isEmpty()) {
        return Result.error(GreetError.EMPTY_NAME);
      }
      return Result.ok(Outcome.of("Hello " + command.name(), new Greeted(command.name())));
    }
  }

  private static class GreetCommandHandlerWithSeveralInterfaces
      implements Supplier<Integer>, CommandHandler<GreetCommand, String, GreetError> {

    @Override
    public Integer get() {
      return 0;
    }

    @Override
    public Result<Outcome<String>, GreetError> handle(final GreetCommand command) {
      return Result.ok(Outcome.of("Hello " + command.name()));
    }
  }

  private abstract static class BaseCommandHandler<C extends Command<T, E>, T, E>
      implements CommandHandler<C, T, E> {}

  private static class GreetCommandHandlerWithBaseClass
      extends BaseCommandHandler<GreetCommand, String, GreetError> {

    @Override
    public Result<Outcome<String>, GreetError> handle(final GreetCommand command) {
      return Result.ok(Outcome.of("Hello " + command.name()));
    }
  }

  private record CountCommand(String text) implements Command<Integer, GreetError> {}

  private static class CountCommandHandler
      implements CommandHandler<CountCommand, Integer, GreetError> {

    @Override
    public Result<Outcome<Integer>, GreetError> handle(final CountCommand command) {
      return Result.ok(Outcome.of(command.text().length()));
    }
  }

  private record FailCommand() implements Command<String, GreetError> {}

  private static class FailCommandHandler
      implements CommandHandler<FailCommand, String, GreetError> {

    @Override
    public Result<Outcome<String>, GreetError> handle(final FailCommand command) {
      throw new IllegalStateException("The handler failed");
    }
  }
}
