package com.github.mariocalin.blablakar.app.config.arch;

import java.time.Duration;

/** How a command ended, and the time it took with its transaction. */
public sealed interface CommandEnding {

  Duration time();

  /** The changes are stored. */
  record Done(Duration time) implements CommandEnding {}

  /** The handler returned an error, so the changes are undone. */
  record Rejected(Duration time, Object error) implements CommandEnding {}

  /** The handler or the commit threw an exception, which the caller gets too. */
  record Failed(Duration time, RuntimeException exception) implements CommandEnding {}
}
