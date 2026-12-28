package com.github.mariocalin.blablakar.app.config.arch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.transaction.support.TransactionOperations.withoutTransaction;

import com.github.mariocalin.blablakar.core.arch.Command;
import com.github.mariocalin.blablakar.core.arch.CommandHandler;
import com.github.mariocalin.blablakar.core.arch.Outcome;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.arch.Traced;
import io.micrometer.tracing.test.simple.SimpleSpan;
import io.micrometer.tracing.test.simple.SimpleTracer;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class TracingCommandBusTest {

  private final SimpleTracer tracer = new SimpleTracer();
  private final TracingCommandBus bus =
      new TracingCommandBus(
          new SpringCommandBus(
              List.of(new OpenDoorCommandHandler()),
              withoutTransaction(),
              event -> {},
              List.of(),
              List.of()),
          tracer);

  @Test
  void shows_only_the_traced_data_of_a_command_and_of_its_value() {
    final var result = bus.handle(new OpenDoorCommand(new DoorId(7), "right", "a note"));

    assertThat(result).isEqualTo(Result.ok(new Door(new DoorId(7), "a secret of the door")));
    final SimpleSpan span = tracer.onlySpan();
    assertThat(span.getName()).isEqualTo("OpenDoorCommand");
    assertThat(span.getTags())
        .isEqualTo(
            Map.of(
                "command.doorId", "7",
                "command.note", "a note",
                "result.id", "7",
                "ending", "done"));
  }

  @Test
  void leaves_out_the_data_without_a_value() {
    bus.handle(new OpenDoorCommand(new DoorId(7), "right", null));

    assertThat(tracer.onlySpan().getTags()).doesNotContainKey("command.note");
  }

  @Test
  void a_rejected_command_shows_its_error_and_is_not_a_failure() {
    final var result = bus.handle(new OpenDoorCommand(new DoorId(7), "wrong", null));

    assertThat(result).isEqualTo(Result.error(OpenDoorError.WRONG_KEY));
    final SimpleSpan span = tracer.onlySpan();
    assertThat(span.getTags())
        .containsEntry("ending", "rejected")
        .containsEntry("rejection", "WRONG_KEY");
    assertThat(span.getError()).isNull();
  }

  @Test
  void a_command_that_throws_an_exception_is_a_failure() {
    assertThatThrownBy(() -> bus.handle(new OpenDoorCommand(new DoorId(7), "broken", null)))
        .isInstanceOf(IllegalStateException.class);

    final SimpleSpan span = tracer.onlySpan();
    assertThat(span.getTags()).containsEntry("ending", "failed");
    assertThat(span.getError()).hasMessage("The key broke");
  }

  private enum OpenDoorError {
    WRONG_KEY
  }

  private record DoorId(int value) {}

  private record Door(@Traced DoorId id, String secret) {}

  private record OpenDoorCommand(@Traced DoorId doorId, String key, @Traced @Nullable String note)
      implements Command<Door, OpenDoorError> {}

  private static class OpenDoorCommandHandler
      implements CommandHandler<OpenDoorCommand, Door, OpenDoorError> {

    @Override
    public Result<Outcome<Door>, OpenDoorError> handle(final OpenDoorCommand command) {
      return switch (command.key()) {
        case "right" -> Result.ok(Outcome.of(new Door(command.doorId(), "a secret of the door")));
        case "broken" -> throw new IllegalStateException("The key broke");
        default -> Result.error(OpenDoorError.WRONG_KEY);
      };
    }
  }
}
