package com.github.mariocalin.blablakar.app.config.arch;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.mariocalin.blablakar.core.arch.Command;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;

class CommandMetricsTest {

  private static final Duration TIME = Duration.ofMillis(20);

  private final SimpleMeterRegistry registry = new SimpleMeterRegistry();
  private final CommandMetrics metrics = new CommandMetrics(registry);

  @Test
  void counts_the_commands_and_adds_their_time() {
    metrics.after(GreetCommand.class, new CommandEnding.Done(TIME));
    metrics.after(GreetCommand.class, new CommandEnding.Done(TIME));

    final Timer timer = timerOf("GreetCommand", "done");
    assertThat(timer.count()).isEqualTo(2);
    assertThat(timer.totalTime(TimeUnit.MILLISECONDS)).isEqualTo(40);
  }

  @Test
  void measures_each_ending_apart() {
    metrics.after(GreetCommand.class, new CommandEnding.Done(TIME));
    metrics.after(GreetCommand.class, new CommandEnding.Rejected(TIME, "EMPTY_NAME"));
    metrics.after(GreetCommand.class, new CommandEnding.Failed(TIME, new RuntimeException()));

    assertThat(timerOf("GreetCommand", "done").count()).isOne();
    assertThat(timerOf("GreetCommand", "rejected").count()).isOne();
    assertThat(timerOf("GreetCommand", "failed").count()).isOne();
  }

  @Test
  void measures_each_command_apart() {
    metrics.after(GreetCommand.class, new CommandEnding.Done(TIME));
    metrics.after(LeaveCommand.class, new CommandEnding.Done(TIME));

    assertThat(timerOf("GreetCommand", "done").count()).isOne();
    assertThat(timerOf("LeaveCommand", "done").count()).isOne();
  }

  private Timer timerOf(final String command, final String ending) {
    return registry
        .get(CommandMetrics.NAME)
        .tag(CommandMetrics.COMMAND, command)
        .tag(CommandMetrics.ENDING, ending)
        .timer();
  }

  private record GreetCommand() implements Command<String, String> {}

  private record LeaveCommand() implements Command<String, String> {}
}
