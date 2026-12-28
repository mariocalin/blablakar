package com.github.mariocalin.blablakar.core.notification.application.event;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.mariocalin.blablakar.core.arch.CommandBus;
import com.github.mariocalin.blablakar.core.arch.Result;
import com.github.mariocalin.blablakar.core.notification.application.command.SendNotificationCommand;
import com.github.mariocalin.blablakar.core.notification.application.command.SendNotificationCommandHandlerError;
import com.github.mariocalin.blablakar.core.notification.domain.NotificationType;
import com.github.mariocalin.blablakar.core.shared.domain.UserId;
import com.github.mariocalin.blablakar.core.trip.domain.TripId;
import com.github.mariocalin.blablakar.core.trip.domain.event.SeatRequested;
import org.junit.jupiter.api.Test;

class NotifyOwnerOfSeatRequestEventHandlerTest {

  private final SeatRequested event =
      new SeatRequested(TripId.generate(), UserId.generate(), UserId.generate());
  private final SendNotificationCommand command =
      new SendNotificationCommand(event.ownerId(), NotificationType.SEAT_REQUESTED, event.tripId());
  private final CommandBus commandBus = mock(CommandBus.class);
  private final NotifyOwnerOfSeatRequestEventHandler sut =
      new NotifyOwnerOfSeatRequestEventHandler(commandBus);

  @Test
  void the_owner_of_the_trip_is_notified() {
    sut.handle(event);

    verify(commandBus).handle(command);
  }

  @Test
  void the_error_of_the_command_is_not_hidden() {
    when(commandBus.handle(command))
        .thenReturn(Result.error(SendNotificationCommandHandlerError.TRIP_DOES_NOT_EXIST));

    assertThatIllegalStateException()
        .isThrownBy(() -> sut.handle(event))
        .withMessageContaining("The trip does not exist");
  }
}
