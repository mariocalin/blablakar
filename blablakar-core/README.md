# blablakar-core

[Documentation](../docs/README.md) / Modules

The domain and the use cases of Blablakar, in plain Java. This module knows nothing about HTTP, Spring or the storage:
[blablakar-app](../blablakar-app/README.md) connects it to the outside world.

This page explains the patterns of the module. For the rules that the code must follow, read the
[developer guide](../docs/technical/developer-guide.md). To see what a feature does today, read its code: the package
tells you where to look.

## No framework

The module has no Spring dependency on purpose, so the compiler stops the domain and the use cases from using it. Keep
its dependencies small libraries that the domain needs, such as a validator for a format. Anything that needs a
framework or a connection to the outside goes behind an interface, as the next sections explain.

## How a feature is organized

Each feature has its own package under `com.github.mariocalin.blablakar.core`, with the same layout:

```text
<feature>/
  domain/                  records, value objects and the error enums of domain methods
  application/             the ports: the repository and other interfaces the use cases need
  application/command/     commands, their handlers and their error enums
  application/query/       queries and their handlers
```

Two packages are not features:

- `arch`: the building blocks that every use case uses, such as `Command`, `Query`, their buses and `Result`.
- `shared`: the shared kernel. Only what every feature needs goes here, such as `UserId`. When you are not sure, keep a
  type in its feature.

## Domain

Domain classes are records that cannot be invalid, as
[Make invalid objects impossible](../docs/technical/developer-guide.md#make-invalid-objects-impossible) explains. In
practice:

- **Value objects** wrap one value and check it in the compact constructor. They throw `IllegalArgumentException` when
  the value is wrong. A static `from` builds them from a raw value, such as a `String`, and ids have a `generate()` for
  new ones.
- **Entities** are records made of value objects. They do not change: a method that changes an entity returns a new one.
- **Business rules that can be rejected** are domain methods that return a `Result` with an error enum of the domain, as
  `Trip.create` and `Trip.requestForASeat` do. They do not throw.

Keep the difference between a constructor and a rule in mind. The constructor checks what is always true, also for data
that already exists. A rule that only applies to a new action, such as "the date of a new trip is in the future", goes
in a method that returns a `Result`. The constructor of `Trip` accepts past dates for this reason.

## Use cases

A use case is a **command** when it changes data and a **query** when it only reads it.

### Commands

A command is a record that declares what it returns on success and the error enum it can return:
`CreateTripCommand implements Command<Trip, CreateTripCommandHandlerError>`. Its handler returns a `Result` of those
types. Each command has its own error enum, even when a domain method already has one: the handler maps the error of
the domain to its own, so the API of the use case does not depend on the internals of the domain.

`CreateTripCommandHandler` is the model to follow. A handler usually:

1. Checks the rules that need data from outside, such as "the owner exists", and returns an error when one fails.
2. Asks other features for what it needs through `QueryBus`.
3. Calls the domain, with the current time from the `Clock` if the rule needs it.
4. Saves the result through a port.

A handler throws a `CommandException` only when something unexpected fails, such as the storage.

### Queries

A query declares the type of its answer: `Query<T>`. A query does not return a `Result`, because a read has no business
rule to break. When there may be no answer, it returns an `Optional`.

Note that `QueryHandler<T, Q>` puts the answer type first, while `CommandHandler<C, T, E>` puts the command first.

Queries that read data of a user take the owner as a parameter, so that nobody gets the data of others. See
[Check who owns the data](../docs/technical/developer-guide.md#check-who-owns-the-data).

### Ports

When a handler needs something from outside, such as storage or password hashing, the feature declares an interface in
`<feature>/application` and `blablakar-app` implements it. The interface speaks the language of the domain: it takes
and returns domain types, not rows or DTOs.

### Buses

`CommandBus` and `QueryBus` are interfaces. Their implementations are in `blablakar-app`, which also finds the handlers,
so a handler has no annotation. Read
[The buses find handlers by reflection](../docs/technical/developer-guide.md#the-buses-find-handlers-by-reflection)
before you add one.

## How features talk to each other

A feature never uses the repository or the domain classes of another feature. It sends a query through `QueryBus` and
only shares ids and events. When a feature needs a small piece of another one, write a query that returns only that
piece, as `FindVehicleSeatsByIdAndOwnerIdQuery` does for the trip feature, instead of returning the whole entity.

To react to something that happens in another feature, write an `EventHandler` of its event in
`<feature>/application/event`. It only sends a command, as `NotifyOwnerOfSeatRequestEventHandler` does.
[Notifications](../docs/technical/notifications.md) explains how the events arrive.

`ArchitectureTest` in `blablakar-app` checks these rules. See
[Keep the layers apart](../docs/technical/developer-guide.md#keep-the-layers-apart).

## Tests

The tests are in the same package as the code they test:

- A `*Test` next to a domain class checks its rules with plain JUnit, without mocks.
- A `*CommandHandlerTest` or `*QueryHandlerTest` checks a use case and each of its errors, with mocks for the bus, the
  ports and a fixed `Clock`.
- `*Mother` classes build valid test data. Add one when you add an entity or a command, and change only what the test is
  about.
- `ResultAssert` checks a `Result` with AssertJ.

The [developer guide](../docs/technical/developer-guide.md#tests) has the rest of the test rules.

## Add a use case

1. Add the command or query to `<feature>/application/command` or `<feature>/application/query`. For a command, add its
   error enum too.
2. Add the handler next to it.
3. If the handler needs something from outside, declare a port in `<feature>/application`.
4. Test the handler and each of its errors.

Then add the adapter in [blablakar-app](../blablakar-app/README.md#add-an-endpoint) and follow the
[checklist for a new use case](../docs/technical/developer-guide.md#checklist-for-a-new-use-case).
