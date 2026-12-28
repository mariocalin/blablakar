# Developer guide

[Documentation](../README.md) / Technical

The rules to follow when you change Blablakar, and the traps that are hard to see in the code. For the setup, the
commands and the project structure, read the [README](../../README.md) first. For what the product should do, read the
[functional specification](../functional/specification.md).

## Before you push

```shell
make format       # fix the code style
make check-fast   # style and unit tests, while you work
make check        # style, unit, integration and acceptance tests. It needs Docker
```

Turn on the [secret scan](../../README.md#secret-scan) of the commits, once in each clone.

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org): `feat:`, `fix:`, `build:`, `test:`,
`style:`. Use `!` and a `BREAKING CHANGE:` footer when API clients have to change something.

## Design rules

### Keep the layers apart

| Layer            | Can use                                          | Must not use                                |
|------------------|--------------------------------------------------|---------------------------------------------|
| `domain`         | Other domain classes, `core/shared`, `core/arch` | Spring, `application`, `app`                |
| `application`    | `domain`, the buses                              | Spring, `app`, HTTP classes                 |
| Adapters (`app`) | `application`, `domain`                          | Repositories from a controller: use the bus |

Each adapter goes in `in` or in `out`, as the [README](../../README.md#architecture) explains. The adapters of `in` and
`out` do not use each other.

`app/email` is not a feature: it sends the emails of any of them, so it must not use a feature. Features use its public
types, `EmailOutbox` and `EmailMessage`.

`domain` and `application` are in the module `blablakar-core`, which does not depend on Spring, so the compiler stops
them from using it. Do not add Spring or a web library to that module. Code that needs Spring goes in `app`.

A feature reads data from another one through `QueryBus`, never through its repository. `CreateTripCommandHandler` is a
good example: it gets the owner and the seats of the vehicle with queries.

Each feature owns its ids and its events. Other features can use them, as they use its queries and the types of their
answers, such as `TripSummary`, but not its other classes. Only the types that every feature needs, such as `UserId`, go
in `core/shared/domain`, the shared kernel.

`ArchitectureTest` checks these rules in `make test`. If you add or change a rule here, change the test too.

### Make invalid objects impossible

- Domain classes are records that validate themselves in the constructor.
- Give each value its own type: `LicensePlate` and `TripId`, not `String`.
- To change an object, return a new one, as `Trip.requestForASeat` does. Copy the collections you receive with
  `Set.copyOf` or `List.copyOf`.

### Return the expected errors

| Situation                                  | What to do                                                      | Response |
|--------------------------------------------|-----------------------------------------------------------------|----------|
| A field of the request is wrong            | Validate it with annotations in the `*Request` record           | `400`    |
| A business rule is not met                 | Return `Result.error(...)` with a value of the error enum        | `400`    |
| The item of the path does not exist        | Throw a `NotFoundException` in the controller                   | `404`    |
| Something unexpected fails in a handler    | Throw a `CommandException`                                      | `500`    |

A command declares what it returns, as in `CreateTripCommand implements Command<Trip, CreateTripCommandHandlerError>`.
To get the value of the `Result`, use a `switch`. It does not compile if you forget the error:

```java
return switch (result) {
  case Result.Ok(final var trip) -> ResponseEntity.ok(mapper.mapToResource(trip));
  case Result.Err(final var error) -> throw new BusinessErrorException(error, error.value());
};
```

The name of the value of the enum is the `type` of the response, so it is part of the API: to rename it breaks the
clients. The text is only a message, and you can change it.

An item that does not exist is a `404` only when its id is in the path, as the trip of `requestSeat` in
`TripController`. When the id is in the body, as the vehicle of a new trip, it is a business error. If the item belongs
to another user who does not share it, answer the same `404`, so that the response does not tell that it exists.

Domain methods that can be rejected return a `Result` too, as `Trip.requestForASeat` does.

### Take each rule from the specification to every layer

A rule on a value starts in the [functional specification](../functional/specification.md), with its id. The value
object is the only place that decides if the value is valid. The request reuses it to answer a `400`, and the database
protects the stored data with its own [limits](#change-the-database-with-migrations).

Value objects throw `IllegalArgumentException`, which becomes a `500`. Every rule of a value object therefore needs its
validation in the request too. `@ValidVehicleModel` shows how to reuse the rule of the domain.

### Keep the OpenAPI document right

Springdoc generates the document of `/api/openapi` from the controllers and their records. It cannot guess everything,
so add what is missing in the Java code:

- **Endpoint**: add `@ApiResponse` with the status of the success, such as `201`. Without it, the document says `200`.
  `@ApiErrorResponses` and `@UnauthorizedResponse` add the errors, as `VehicleEndpoint` does.
- **Public endpoint**: add `@SecurityRequirements` without values, as `UserEndpoint` does. The others need a token.
- **Limits**: our own annotations, such as `@ValidUsername`, do not reach the document. Repeat the limit next to them
  with `@Schema`, as `RegisterUserRequest` does.
- **Required fields**: every component of a record is required, unless it is `@Nullable`. `RequiredComponentsConverter`
  does it.
- **Errors of a new command**: add its error enum to `BUSINESS_ERRORS` in `OpenApiConfig`, so that the document lists
  its types. `@NotFoundResponse` adds the `404`. Leave out the errors that become a `404`.
- **Values of an enum**: a `String` that comes from an enum needs `@Schema(implementation = ...)`, as the status of
  `TripResource` has.

The document only describes the rules. The value objects and the validation of the request still decide.

### Use UTC, and ask the `Clock` for the time

Use `OffsetDateTime` for dates with time and convert them to UTC, as `TripDate` does. Handlers get the current time from
the `Clock` they receive in the constructor, as in `OffsetDateTime.now(clock)`, so that tests can set it with
`Clock.fixed`. `ClockConfig` gives them a clock in UTC.

### One transaction for each use case

`SpringCommandBus` and `SpringQueryBus` open a transaction before they call the handler. The queries that a command
handler sends use the transaction of the command.

- If a command handler returns `Result.error(...)` or throws an exception, all its changes are undone.
- Annotate each repository with `@Transactional(propagation = Propagation.MANDATORY)`, as `JdbcTripRepository` does. It
  never opens a transaction: it fails if there is none. Code that uses a repository without a bus must open one, as
  `UserSubjectDetails` does for the login.
- A command handler returns its value and its events in an `Outcome`, as `RequestSeatCommandHandler` does. The bus
  publishes the events after the commit. [Notifications](notifications.md#decisions) explains why.
- An event handler only decides what to do, and sends a command to do it, as `NotifyOwnerOfSeatRequestEventHandler`
  does. The command has its own transaction. If it returns an error, throw an exception, so that the error is logged.
- Do not send a command from a command handler or a query handler.
- Do not call slow external services, such as an email server, from a handler: it holds a database connection until it
  ends. Store the work and do it later, as the [email outbox](notifications.md#emails-go-through-an-outbox) does.
- The isolation is `READ COMMITTED`, set in `application.properties`. With the default of MariaDB, `REPEATABLE READ`, a
  transaction keeps seeing the data of its first read, so a handler that reads something before it locks a row would
  not see the last changes of that row. `SpringCommandBusIT` checks it.

### Observe every command with pre-handlers and post-handlers

For something that every command needs, such as logs or metrics, add a `@Component` in `app/config/arch` that
implements `CommandPreHandler`, `CommandPostHandler` or both, as `CommandLogger` and `CommandMetrics` do.
`SpringCommandBus` finds it. It runs each command in this order:

1. The pre-handlers.
2. The transaction, with the command handler.
3. The post-handlers. They get a `CommandEnding`: `Done`, `Rejected` or `Failed`, with the time.
4. The events, if the command is done.

- If the order between them matters, use `@Order`.
- They only observe. One that fails is logged, and the command goes on, because its changes can be stored already.
- They get the class of the command, not its content, so that personal data does not reach the logs or the metrics.
- Do not put business logic in them: nobody would see it when they read the use case. A rule goes in the domain or in
  the command handler, and a reaction to a change goes in an event handler.

`CommandMetrics` measures every command, so a new use case needs no code. Give the tags of a metric only a few possible
values, such as the class of the command: an id would create a new metric for each value. The
[README](../../README.md#metrics) shows how to read the metrics.

The queries have no pre-handlers or post-handlers.

### Change the database with migrations

The tables are in `blablakar-app/src/main/resources/db/migration`. Flyway runs the new files when the application
starts.

- Never change a migration that is already in `main`: Flyway checks the old files, and the application does not start if
  one is different. Add a new file with the next number, such as `V6__create_notification_preferences.sql`
  after `V5__create_email_outbox.sql`.
- Write one change in each file. MariaDB cannot undo a `CREATE` or an `ALTER`, so a file that fails in the middle leaves
  the first half done.
- Protect each "only one" rule with a `UNIQUE` constraint, and return its error from the repository, as
  `JdbcUserRepository` does. The check of the handler is not enough: two requests at the same time can both pass it.
- Do not read an object, change it and store it in separate steps: a change made in between is lost. Use a method that
  locks the row, as `TripRepository.update` does.
- Give each text column the limit of its value object. A longer value is a `500`.
- Protect the ranges of numbers and dates, and the simple formats, with a `CHECK` constraint, as
  `V2__create_vehicles.sql` does. Leave out the rules that MariaDB measures in another way. For example, an emoji
  is two characters in Java and one in MariaDB, so a `CHECK` of the minimum length of the username could reject a valid
  one.
- Create the tables with the collation `utf8mb4_nopad_bin`, which compares the exact text, as Java does.

### Check who owns the data

- Every endpoint starts with `/api/`, and needs a token by default. Public ones are listed in `WebSecurityConfig`.
  Outside `/api/`, every `GET` is public, because it is the web client, so `ArchitectureTest` fails if an endpoint is
  out of `/api/`.
- Take the user from `currentUser()` in the controller, never from the request.
- Include the owner in the query, as `FindVehicleByIdAndOwnerIdQuery` does, so that nobody can read the data of others.

### Log what happened, and never personal data

Use the `Logger` of SLF4J, as `CommandLogger` does. Spring Boot brings it with Logback. Choose the level by who needs
the line:

| Level   | When                                         | Example                                          |
|---------|----------------------------------------------|--------------------------------------------------|
| `error` | Something failed and somebody has to look    | A `500`, an email without attempts left          |
| `warn`  | Something failed, but the application goes on | An email that will be tried again               |
| `info`  | Something happened in the business           | The result of a command, a login that is rejected |
| `debug` | Details to find a problem                    | A query, the wrong fields of a `400`             |

- Do not log in `blablakar-core`. `CommandLogger` logs the result and the time of every command, and
  `SpringQueryBus` the time of every query, so a new use case needs no code.
- The [traces](tracing.md) show only the data with `@Traced`. Never add it to personal data.
- Never log passwords, tokens, emails or the content of a command, a query or a request. Log ids. The
  message of an exception can have them too, as the answer of an email server: `SmtpEmailSender` leaves it out.
- Log an exception once, where it is handled, and pass it as the last argument to keep its stack trace. Do not log it
  and throw it again.
- Use `{}` for the values instead of joining texts.

`RequestIdFilter` gives an id to each request, and every line of that request has it after the thread, with the id of
its [trace](tracing.md). Search for the id to see all that happened in the request. The local cloud also sends the
log to [Grafana](tracing.md#see-the-log). The `local` profile shows the `debug` lines of Blablakar. To see them in
another profile, set `logging.level.com.github.mariocalin.blablakar=debug`.

## Traps

### A `401` can hide a wrong path

Without a valid token, every path of `/api/` that is not public answers `401`, also a path that does not exist. A
missing trailing slash is the usual case: it is `POST /api/v1/vehicle/`, not `POST /api/v1/vehicle`. With a valid
token, the same request gets a `404`.

A path without the `/api` prefix is not part of the API: a `GET` gets the page of the web client, and other methods
get a `401`.

If you get an unexpected `401`, read the `WWW-Authenticate` header first. With `error="invalid_token"`, its
`error_description` says what is wrong with the token. Without an error, the request had no token. `ApiExceptionHandler`
turns any exception it has no specific handler for into a `500` and logs it as an error.

### The buses find handlers by reflection

`HandlerConfig` creates a bean for each class in `core` that implements `CommandHandler`, `QueryHandler` or
`EventHandler`, so handlers need no Spring annotation. The bus reads the command, query or event type
from the generic types of the handler class, through its interfaces and its base classes. The handler must not be
proxied by Spring. For example, `@Transactional` on a handler stops the application from starting.

There must be only one handler for each command or query. If there are two, the application does not start. An event can
have many handlers, or none.

A command without a handler compiles and starts. It only fails when somebody sends it.

### The build fails on possible nulls

NullAway checks the production code. Everything in `com.github.mariocalin.blablakar` and its subpackages is non-null
unless it has the `@Nullable` of JSpecify. This is set in the root `pom.xml`, so `@NullMarked` and
`package-info.java` are not needed.

Fix the null instead of hiding the error with `@SuppressWarnings`.

## Tests

| What you want to check            | Where                                | How                                       |
|-----------------------------------|--------------------------------------|-------------------------------------------|
| Rules of a value object or entity | `*Test` next to the domain class     | Plain JUnit, without mocks                |
| A use case and each of its errors | `*CommandHandlerTest`                | Mocks for the bus, repository and dates   |
| Validation of a request           | `*ControllerTest`                    | Standalone `MockMvc`, without Spring      |
| A repository                      | `*RepositoryIT`                      | `@RepositoryTest`, against a real MariaDB |
| The OpenAPI document              | `OpenApiConfigTest`                  | The real controllers, without a database  |
| The transactions of the commands  | `SpringCommandBusIT`                 | `@RepositoryTest`, without a transaction  |
| A business rule seen by the user  | `.feature` in `blablakar-acceptance` | Cucumber, against the running application |

### Structure of a unit test

Every unit test of `blablakar-core` has the same structure. `SendNotificationCommandHandlerTest` is a good example.

- Put the test in the package of the class that it tests.
- Name each test as the rule that it checks, in `snake_case`: `the_owner_must_exist`, not
  `should_return_error_when_owner_is_not_found`. Do not use `@DisplayName`.
- Write three blocks, separated by an empty line and without comments: prepare the data, do the action, check the
  result. A test of one expression, such as the validation of a value object, can do the action inside the assertion.
- Order the class like this: constants, test data, mocks, `sut` (the object under test), tests and private methods.
- Create the mocks and the `sut` in their fields. JUnit creates a new object of the class for each test, so you do not
  need `@BeforeEach`, `reset` or `@TestInstance`.
- If several tests prepare the same thing, move it to a private method that starts with `given`, such as
  `givenTheOwnerExists`.
- Use `verify` only for the effects, such as what is stored or sent. Do not verify the queries that the test prepares
  with `when`: the result already depends on them.

### Rules for all the tests

- Build the data that only one test class uses in a private method of that class, such as `commandWith` in
  `CreateTripCommandHandlerTest`. If several classes need it, use a `*Mother` class, such as `VehicleMother`.
- Show in the test the values that its result depends on.
- Check command results with `ResultAssert`.
- `make test` does not run the `*IT` classes, because they need Docker. `make integration` does.
- To find code without tests, run `make coverage`. [Test coverage](coverage.md) explains its report.
- Controller tests do not load the security configuration. Only the acceptance tests check tokens and permissions.
- Write features in business language, without paths, status codes or JSON. Those go in the step classes and
  `BlablakarApi`. [Add a Cucumber feature](acceptance-feature.md) explains the process.
- Acceptance scenarios share one running application, so use random data for anything that must be unique.

## Checklist for a new use case

- [ ] The command or query, its handler and its error enum are in `application`.
- [ ] The request validates every rule that the value objects check.
- [ ] The controller handles the error of the result.
- [ ] The OpenAPI document has the status, the errors and the limits of the endpoint.
- [ ] The query or the handler checks the owner of the data.
- [ ] There are tests for the handler, for the request validation and a `.feature` for the business rule.
- [ ] The ids of the command, and of its value, have `@Traced`. Its personal data does not.
- [ ] The API table of the README and the [project status](../functional/project-status.md) are up to date.
- [ ] `make check` passes.
