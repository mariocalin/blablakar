---
paths:
  - "**/*.java"
---

# Java style

`make format` takes care of the layout. These are the conventions that it does not check. Some older classes do not
follow them all: follow the rule, not the old class, and do not fix old code unless the task is about it.

## Variables

- Make fields, parameters, local variables, `catch` parameters and pattern variables `final`. The exceptions are record
  components and the parameters of interface methods.
- Use `final var` when the right side shows the type, as in `final var trip = new Trip(...)`. Otherwise write the type:
  `final CreateTripCommand command = createCommandFromRequest(request)`.

## Classes

- Use records for value objects, entities, commands, queries, requests and resources.
- Check the components in the compact constructor: `requireNonNull(origin, "origin must not be null")`.
- Give value objects a static `from` factory: `TripName.from(request.name())`.
- Read records with their accessors, such as `trip.date()`. Do not add `getX` methods.
- Inject dependencies through the constructor, without `@Autowired`. Do not use Lombok.

## Methods

- Return early for each error, and keep the successful path last and without nesting.
- Move conditions to private methods with a name that reads as a question, such as `isTripDatePast`.
- Return `Optional` when there may be no value. Use `@Nullable` only for parameters and record components.

## Comments and messages

- Write everything in English: names, comments and error messages.
- Comment only what the code cannot say, such as the reason for a decision. Do not describe the steps of a method.
- Use Javadoc for contracts that the signature does not show. Most classes do not need it.

## Names

| Class              | Name                                                    | Package                    |
|--------------------|---------------------------------------------------------|----------------------------|
| Command            | `CreateTripCommand`, `CreateTripCommandHandler`         | `application.command`      |
| Error of a command | `CreateTripCommandHandlerError`, an enum with `value()` | `application.command`      |
| Query              | `FindUserByIdQuery`, `FindUserByIdQueryHandler`         | `application.query`        |
| Repository         | `TripRepository`                                        | `application`              |
| Repository adapter | `JdbcTripRepository` and `TripRow`                      | `app.trip.out.persistence` |
| Endpoint           | `TripEndpoint` (mappings) and `TripController`          | `app.trip.in.web.v1`       |
| Request body       | `CreateTripRequest`                                     | `app.trip.in.web.v1`       |
| Response body      | `TripResource` and `TripResourceMapper`                 | `app.trip.in.web.v1`       |
