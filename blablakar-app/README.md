# blablakar-app

[Documentation](../docs/README.md) / Modules

The Spring Boot application of Blablakar. It connects the use cases of [blablakar-core](../blablakar-core/README.md) to
the outside world: it receives HTTP requests, checks tokens, stores data and builds the command and query buses. It is
the only module that starts.

This page explains the patterns of the module. For the API and how to start the application, read the
[README](../README.md). For its properties and its profiles, read [Configuration](../docs/technical/configuration.md).
For the rules that the code must follow, read the [developer guide](../docs/technical/developer-guide.md).

## How the packages are organized

Everything is under `com.github.mariocalin.blablakar.app`. There are three kinds of package:

- `<feature>`: the adapters of one feature of `blablakar-core`, split by direction, as the
  [README](../README.md#architecture) explains:
  - `in/web/v1`: the HTTP API of the feature. The version is part of the package, so a new version of the API can live
    next to the old one.
  - `in/web/validation`: validation annotations that reuse the rules of the domain.
  - `out/<technology>`: the implementations of the ports of the feature, such as `out/persistence`.
- `shared`: adapters that every feature uses, such as the error handling of the API.
- `config`: the Spring wiring: security, JWT, the clock and the buses. It has no business logic.

`auth` is a feature of this module only: login is a concern of the API, not a use case of the core.

## The buses

`HandlerConfig` turns every handler of `blablakar-core` into a Spring bean, so a handler gets its ports, `Clock` or
`QueryBus` in the constructor as any other bean. `SpringCommandBus` and `SpringQueryBus` read the type of the command or
query from the generic types of each handler and route by that type.

The buses also open [the transaction of each use
case](../docs/technical/developer-guide.md#one-transaction-for-each-use-case) and
[log it](../docs/technical/developer-guide.md#log-what-happened-and-never-personal-data). After the commit,
`SpringCommandBus` publishes the events of the command. It also runs the
[pre-handlers and
post-handlers](../docs/technical/developer-guide.md#observe-every-command-with-pre-handlers-and-post-handlers) of every
command, such as `CommandLogger` and `CommandMetrics`. `TracingCommandBus` wraps it to add [the
traces](../docs/technical/tracing.md). The buses do not retry or catch errors: the exception of a handler reaches
`ApiExceptionHandler` as it is.

Reading types by reflection has limits. They are in
[The buses find handlers by reflection](../docs/technical/developer-guide.md#the-buses-find-handlers-by-reflection).

## Web layer

Each feature splits its HTTP API in the same way. `TripController` is the model:

| Class                | Role                                                                    |
|----------------------|-------------------------------------------------------------------------|
| `*Endpoint`          | An interface with the Spring mappings: paths, methods and `@Valid`       |
| `*Controller`        | Implements the endpoint. Extends `RestBaseController` to get the buses  |
| `*Request`           | A record for the request body, with its validation annotations          |
| `*Resource`          | A record for the response body                                          |
| `*ResourceMapper`    | Turns a domain record into a resource                                   |

The endpoint interface keeps the HTTP details apart, so the controller only has the logic of the adapter. The resources
keep the domain out of the JSON: a change in a domain record does not change the API.

A controller method does three things and nothing else:

1. Builds the command or query from the request and `currentUser()`. Value objects are created here, with their `from`
   factories.
2. Sends it through the bus.
3. Turns the `Result` into a `ResponseEntity` with a `switch`. A new resource returns `201 Created` with its path in the
   `Location` header. An error becomes a `BusinessErrorException` with the value of the error enum.

### Validation

A request must reject every value that a value object would reject, because a value object that throws in the
controller gives a `500`, not a `400`. Use the standard annotations when they are enough. When they are not, write an
annotation whose validator calls the value object and returns `false` if it throws, as `@ValidVehicleModel` does. The
rule then lives only in the domain.

See [Return the expected errors](../docs/technical/developer-guide.md#return-the-expected-errors).

### Errors

`ApiExceptionHandler` is the only place that turns exceptions into responses. Every error has the same JSON body,
`ApiError`, which the [README](../README.md#api) shows:

- Wrong input gives a `400` with the type `WRONG_PARAMETERS`. The `error` field has the reason for each wrong field.
- A business error gives a `400`. Its type is the name of the value of the error enum, such as `NO_SEATS_AVAILABLE`.
- An item of the path that does not exist, such as a trip or a vehicle, gives a `404` with the type `NOT_FOUND`.
- Anything else gives a `500` with the type `INTERNAL_ERROR` and no detail, so internal messages do not reach the
  client.
- The errors of Spring MVC, such as a wrong HTTP method, keep their own status.

To give a new exception its own response, add a handler method there instead of catching it in the controller.

## Security

The API is stateless: a user gets a JWT at `POST /api/token` with HTTP Basic and sends it in the
`Authorization: Bearer <token>` header of every other request. Spring Security checks the password and the token with
its own parts, and controllers read the user with `currentUser()` of `RestBaseController`, never from the request.

[Authentication](../docs/technical/authentication.md) explains the whole flow, the responses when it fails, its limits
and where the code is.

A `401` can also hide a path that does not exist. See
[A 401 can hide a wrong path](../docs/technical/developer-guide.md#a-401-can-hide-a-wrong-path).

## Output adapters

The ports of the core are implemented in `<feature>/out` as Spring `@Component` beans. They translate between the domain
and the technology, and nothing else: business rules stay in the core.

The repositories store the data in MariaDB with Spring Data JDBC. `out/persistence` has two classes for each feature:

| Class             | Role                                                                                       |
|-------------------|--------------------------------------------------------------------------------------------|
| `Jdbc*Repository` | Implements the port with `JdbcAggregateOperations`                                         |
| `*Row`            | A record with the columns of the table. It converts the domain object to a row, and back   |

The row keeps the annotations of Spring Data out of the domain. The domain creates the ids, so a new object is stored
with `insert`: `save` would update a row that does not exist.

To change a table, read
[Change the database with migrations](../docs/technical/developer-guide.md#change-the-database-with-migrations).

## Tests

```shell
mvn -q test -pl blablakar-app -am -Dsurefire.failIfNoSpecifiedTests=false
mvn -q test -pl blablakar-app -am -Dtest=TripControllerTest -Dsurefire.failIfNoSpecifiedTests=false
```

`-am` builds `blablakar-core` first.

- **Controller tests** build the controller by hand, with mocked buses and `ApiExceptionHandler` as the controller
  advice. They check the validation of the requests and the mapping of errors, without Spring or security. Tokens are
  only tested by the acceptance tests, in [blablakar-acceptance](../blablakar-acceptance/README.md).
- **`ArchitectureTest`** checks the design rules of the developer guide with ArchUnit, over the classes of both modules.
  It has a list of the features: add a new feature to it.
- **Repository tests** (`*RepositoryIT`) use `@RepositoryTest`, which starts one MariaDB in Docker for all of them, runs
  the migrations and rolls back each test. Run them with `make integration`.
- The configuration and the shared web classes have their own unit tests, next to them.

## Add an endpoint

1. Add the method and its mapping to the `*Endpoint` interface of the feature.
2. Add the request record with its validation, and the resource and its mapper if the response is new.
3. Implement the method in the `*Controller`: build the command or query, send it through the bus and handle the error
   of the `Result`.
4. If the endpoint is public, add its path to `WebSecurityConfig`.
5. If the use case needs a new port, implement it in `<feature>/out`.
6. Add a `*ControllerTest` for the validation.

The use case itself goes in [blablakar-core](../blablakar-core/README.md#add-a-use-case).
