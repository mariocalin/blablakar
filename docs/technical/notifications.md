# Notifications

[Documentation](../README.md) / Technical

How Blablakar tells users that something changed in a trip, and how you add a new channel, such as push. For what is
notified and when, read [Notifications](../functional/specification.md#14-notifications) in the functional
specification.

The owner of a trip is notified of each seat request. The other notifications and the preferences are only a design:
[Project status](../functional/project-status.md) says what is done.

## Goals

- Add a channel without changing the use cases or the code that decides who gets a notification.
- Keep the features apart: the trip feature does not know that notifications exist.
- A notification that fails does not stop the change that caused it (`NOT-2.3`).

## Overview

```mermaid
sequenceDiagram
    participant Handler as RequestSeatCommandHandler
    participant Bus as CommandBus
    participant Dispatcher as SpringEventDispatcher
    participant Notify as NotifyOwnerOfSeatRequestEventHandler
    participant Send as SendNotificationCommandHandler
    participant Queries as QueryBus
    participant Email as EmailNotificationChannel
    participant Outbox as email_outbox
    participant Sender as EmailOutboxDispatcher

    Bus->>Handler: handle(RequestSeatCommand)
    Handler->>Handler: Save the trip
    Handler-->>Bus: Outcome with the value and SeatRequested
    Bus->>Bus: Commit the transaction
    Bus->>Dispatcher: SeatRequested, through Spring
    Dispatcher->>Notify: handle(SeatRequested)
    Notify->>Bus: handle(SendNotificationCommand)
    Bus->>Send: handle(SendNotificationCommand)
    Send->>Queries: FindUserEmailByIdQuery(owner)
    Send->>Queries: FindTripSummaryByIdQuery(trip)
    Send->>Email: send(recipient, notification)
    Email->>Outbox: Add the email
    Sender->>Outbox: Later, claim a pending email
    Sender->>Sender: Send it with SMTP
    Sender->>Outbox: Mark it as sent
```

1. A command handler saves its change and returns a **domain event**, such as `SeatRequested`. The event is a record
   with the ids that the notification needs: the trip, the owner and the user. The `CommandBus` publishes it when the
   transaction of the command is committed. If the transaction fails, nothing is saved and nothing is published.
2. `SpringEventDispatcher` gives the event to every **event handler** of its type. Unlike a command, an event can have
   many handlers, or none.
3. The event handlers of the notification feature decide **who** gets a notification and of **what**. They send a
   `SendNotificationCommand` for each recipient.
4. `SendNotificationCommandHandler` reads the email of the recipient and the summary of the trip, and sends the
   notification through the **channel**. When there are preferences, it will use each channel that is on.
5. Each **channel** is an adapter that implements the port `NotificationChannel`. It turns the notification into its
   own format, such as the subject and body of an email, and sends it.
6. The email channel does not send the email: it adds it to the [outbox](#emails-go-through-an-outbox), in the
   transaction of the command. `EmailOutboxDispatcher` sends it later.

## Events

The events are part of the domain of the feature that produces them, because they say what happened in that feature.
Each one is a record in `core/<feature>/domain/event`:

| Event                  | Produced by                  | Rule      |
|------------------------|------------------------------|-----------|
| `TripUpdated`          | `UpdateTripCommandHandler`   | `TRP-2.3` |
| `TripDeleted`          | `DeleteTripCommandHandler`   | `TRP-3.2` |
| `SeatRequested`        | `RequestSeatCommandHandler`  | `TRP-4.2` |
| `SeatRequestAccepted`  | `AcceptSeatCommandHandler`   | `TRP-5.3` |
| `SeatRequestRejected`  | `RejectSeatCommandHandler`   | `TRP-5.3` |
| `SeatRequestWithdrawn` | `WithdrawSeatCommandHandler` | `TRP-6.3` |

Only `SeatRequested` and its handler exist. The other names are the ones that they will have.

An event carries ids and the values that change, not whole entities. `TripDeleted` carries the ids of the users with a
request, because after the deletion nobody can read them from the trip.

## The parts

### In `core/arch`

| Type              | What it does                                                              |
|-------------------|---------------------------------------------------------------------------|
| `DomainEvent`     | The marker interface of the events, as `Command` and `Query` are          |
| `Outcome<T>`      | What a command handler returns when it succeeds: the value and the events |
| `EventHandler<E>` | `void handle(E event)`. Found by reflection, as the other handlers        |

### In `core/notification`

| Type                      | Package               | What it does                                           |
|---------------------------|-----------------------|--------------------------------------------------------|
| `NotificationType`        | `domain`              | One value for each event, such as `SEAT_REQUESTED`     |
| `Notification`            | `application`         | The type and the summary of the trip                   |
| `Recipient`               | `application`         | How to reach the user: the email for now               |
| `NotificationChannel`     | `application`         | The port: `send(Recipient, Notification)`              |
| `Notify*EventHandler`     | `application.event`   | One for each event: who is notified and of what        |
| `SendNotificationCommand` | `application.command` | Sends one notification to one user                     |

The preferences (`NOT-3`) will add these:

| Type                                   | Package               | What it does                                                |
|----------------------------------------|-----------------------|-------------------------------------------------------------|
| `Channel`                              | `domain`              | The channels: `EMAIL` for now                               |
| `NotificationPreferences`              | `domain`              | The `UserId` and the `Set<Channel>` that is on              |
| `NotificationPreferencesRepository`    | `application`         | Keeps the preferences                                       |
| `UpdateNotificationPreferencesCommand` | `application.command` | `NOT-3.2`                                                   |
| `FindNotificationPreferencesQuery`     | `application.query`   | `NOT-3.1`. Without stored preferences, it gives the default |

### In `app`

| Type                        | Package                  | What it does                                                 |
|-----------------------------|--------------------------|--------------------------------------------------------------|
| `SpringEventDispatcher`     | `config.arch`            | Gives each published event to its handlers                   |
| `EmailNotificationChannel`  | `notification.out.email` | Writes the text of the email and adds it to the outbox       |
| `EmailOutbox`               | `email`                  | The way to send an email. It is public, with `EmailMessage`  |
| `JdbcEmailOutboxRepository` | `email`                  | Keeps the emails of the outbox, in the table `email_outbox`  |
| `EmailOutboxDispatcher`     | `email`                  | Sends the pending emails of the outbox                       |
| `EmailSender`               | `email`                  | The interface that the dispatcher uses to deliver an email   |
| `SmtpEmailSender`           | `email`                  | Delivers it to the SMTP server of `spring.mail.*`            |

`HandlerConfig` also creates a bean for each `EventHandler`. The preferences will add their repository in
`notification.out.persistence`, and `NotificationPreferencesController` in `notification.in.web.v1`, with `GET` and
`PUT /api/v1/notification/preferences`.

## Decisions

### Events instead of a call from the trip handlers

A trip handler could call the notification feature directly. But then the trip feature would use the classes of another
feature, which the [design rules](developer-guide.md#keep-the-layers-apart) do not allow, and each new reaction to a
change would change the handler. With events, the trip handler only says what happened.

### The channel builds its own message

`Notification` has the data, not the text. An email needs a subject and a body, and a push needs a short title. Each
channel writes its own text from the `NotificationType`, so a new channel does not change the others.

### An event handler only sends commands

An event handler turns "this happened" into "do that". The work is in a command, so it can be tested and reused without
the event, and it has its own transaction. `ArchitectureTest` checks that an event handler only has the `CommandBus`.

Nobody waits for the answer of an event. If the command returns an error, the event handler throws an exception, and
`SpringEventDispatcher` logs it.

### The bus does not know who handles the events

`SpringCommandBus` publishes with the `ApplicationEventPublisher` of Spring, and `SpringEventDispatcher` listens. If the
bus called the event handlers, the dependencies would go in a circle, because the event handlers need the bus.

A command can still produce an event that sends another command. Nothing stops an endless loop, so do not write two
events that cause each other.

### The data of other features comes from small queries

`SendNotificationCommandHandler` gets the email with `FindUserEmailByIdQuery` and the trip with
`FindTripSummaryByIdQuery`, because each feature reads data of the others through queries. `TripSummary` has plain
values, so the notification feature does not use the domain of the trips. A push channel will need the devices of the
user. They will have their own query when push exists.

### The channels are an enum

`Channel` will be an enum, so preferences can only name channels that exist. To add one, you add a value, and the
compiler tells you which `switch` must handle it.

### The handler returns its events

A command handler returns `Result<Outcome<T>, E>`. `Outcome` has the value for the caller and the events, so only a
success can have events. The `CommandBus` publishes them and gives the caller a `Result<T, E>`, so controllers do not
know about events.

The other option was a collector, where the handler adds its events during the command. It hides the events from the
signature, and needs a mock in the tests and care to keep the events of each command apart.

### Events are published only if the transaction is committed

Each command runs in [one transaction](developer-guide.md#one-transaction-for-each-use-case), and its events wait until
the commit. If the handler returns an error, throws an exception or the commit fails, the events are discarded, so
nobody is notified of a change that does not exist.

Publishing is a step of `SpringCommandBus`, not a
[post-handler](developer-guide.md#observe-every-command-with-pre-handlers-and-post-handlers), because a post-handler
only observes the command and does not get its events.

If the application stops between the commit and the publication, the change is stored and its events are lost. This is
accepted for now: [an outbox of events](#synchronous-and-failures-are-logged) would solve it.

### Emails go through an outbox

An email server can be slow or down. So `EmailNotificationChannel` only stores the email, and `EmailOutboxDispatcher`
sends it later, without a database transaction. The request does not wait, and a failed email is tried again.

The outbox and its dispatcher are in the package `app.email`, which knows nothing about notifications or other
features. The rest of the application only uses `EmailOutbox` and `EmailMessage`.

Each instance of the application has a dispatcher, which looks for pending emails every
`email.dispatch-delay`. To send one:

1. In a transaction, it claims the email: it adds one attempt and hides the email for 1 minute. It locks the row with
   `FOR UPDATE SKIP LOCKED`, so two instances never claim the same one.
2. It sends the email, without a transaction.
3. In another transaction, it marks the email as sent.

An email that fails is tried again when the minute ends. After 3 attempts it is marked as `FAILED` and logged.
`SmtpEmailSender` must give up well before a minute, or another instance sends the email too, so
`application.properties` sets its timeouts. An email can also be sent twice if the application stops between steps 2
and 3.

Sent and failed emails stay in the table.

### Synchronous, and failures are logged

`SpringEventDispatcher` calls the event handlers in the same thread, after the commit. It catches the exception of each
one, logs it as an error and goes on with the next one. The change is already stored, so the user must not get an error
(`NOT-2.3`). When there is more than one channel, a channel that fails must not stop the others either.

The [outbox](#emails-go-through-an-outbox) keeps the emails, not the events. If the application stops after the commit
of a command and before its emails are stored, they are lost. An outbox of events, which stores them in the transaction
of the command, would solve it. The `CommandBus` has the events before the commit, so the command handlers would not
change. But the event handlers would have to accept duplicates.

### The emails of your machine go to Mailpit

[Mailpit](https://mailpit.axllent.org) is an SMTP server for development. It accepts the emails to any address, shows
them in a web page and delivers none, so you need no accounts and nobody gets an email by mistake. The application has
the same `SmtpEmailSender` in every environment, and only the [configuration](configuration.md#emails) changes.

| Started by        | Emails                  |
|-------------------|-------------------------|
| `make run`        | `http://localhost:8025` |
| `make acceptance` | `http://localhost:8026` |
| `make cloud`      | `http://localhost:8027` |

Mailpit keeps the emails until it stops. To see how the outbox tries again, stop only Mailpit and request a seat:

```shell
docker compose --file blablakar-app/compose.local.yaml stop mailpit
docker compose --file blablakar-app/compose.local.yaml start mailpit
```

Mailpit does not say whether a real server, such as the one of Gmail, would accept the email or treat it as spam. That
depends on the domain of the sender and on its SPF, DKIM and DMARC records.

## Add a channel

For example, push:

1. Add `PUSH` to `Channel`. Fix each `switch` that the compiler shows.
2. Write `PushNotificationChannel` in `app/notification/out/push`. It implements `NotificationChannel` and is a Spring
   bean. The first time, change `SendNotificationCommandHandler` to use a list of channels.
3. If the channel needs data of the user that does not exist, such as the devices, add it to its feature, read it
   with a query and add it to `Recipient`.
4. Decide if the channel is on by default (`NOT-3.3`) and add a rule to the functional specification.

The use cases of the trips, the events and the event handlers do not change.

## Tests

| What                                                  | Where                                                              |
|-------------------------------------------------------|--------------------------------------------------------------------|
| A command returns its event                           | `*CommandHandlerTest`                                              |
| Events are published only after the commit            | `SpringCommandBusTest` and `SpringCommandBusIT`                    |
| An event handler that fails does not stop the others  | `SpringEventDispatcherTest`                                        |
| Each `EventHandler` names one event type              | `SpringEventDispatcherTest`: if not, the application does not start |
| Who gets each notification and of what                | `Notify*EventHandlerTest`, with a mock `CommandBus`                |
| The data of the notification                          | `SendNotificationCommandHandlerTest`                               |
| The text of the email                                 | `EmailNotificationChannelTest`                                     |
| The attempts of an email                              | `EmailOutboxDispatcherTest`                                        |
| The sender of the email, and its errors               | `SmtpEmailSenderTest`                                              |
| Two instances do not claim the same email             | `JdbcEmailOutboxRepositoryIT`                                      |
| A user is notified                                    | A `.feature` in `blablakar-acceptance`                             |

The acceptance tests read the emails from Mailpit, with `MailpitApi`, so they also check the delivery with SMTP.

## Open points

- Which email server to use in production.
- When to delete the old emails of the outbox.
- The format of `PUT /api/v1/notification/preferences`: the list of channels that are on, or one flag for each channel.
