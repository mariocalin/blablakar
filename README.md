# Blablakar

Blablakar is a REST API for sharing car trips: users register, add their vehicles and publish trips that other users
can join.

It is a showcase project, built to illustrate Java development with clean code principles and clean architecture. It is
a work in progress: the [functional specification](docs/functional/specification.md) describes the whole product, and
[Project status](docs/functional/project-status.md) lists what is implemented so far. The
[documentation index](docs/README.md) has all the documents.

> Blablakar is a personal project to learn and to show code. It has no relation with BlaBlaCar, which has not approved
> or sponsored it.

![The web client, with the form to publish a trip from Murcia to Madrid and its route on a map](docs/images/publish-a-trip.png)

## How it works

A request goes through the adapters to a use case, and the use case works with the domain:

```mermaid
flowchart LR
    Client["Web client<br/>or other API client"]
    subgraph app["blablakar-app, with Spring Boot"]
        In["Adapters in<br/>REST controllers"]
        Bus["CommandBus<br/>and QueryBus"]
        Out["Adapters out<br/>repositories, email"]
    end
    subgraph core["blablakar-core, plain Java"]
        Handlers["Application<br/>command and query handlers"]
        Domain["Domain<br/>records that validate themselves"]
    end
    External[("MariaDB<br/>and email server")]

    Client -->|HTTP| In
    In --> Bus
    Bus --> Handlers
    Handlers --> Domain
    Handlers -->|"through interfaces"| Out
    Out --> External
```

These are the main decisions:

- **The core does not know Spring.** The domain and the use cases are in their own Maven module, without Spring, so the
  compiler rejects any use of it. ArchUnit checks
  [the other rules between layers](docs/technical/developer-guide.md#keep-the-layers-apart).
- **The expected errors are values, not exceptions.** A use case returns a `Result`, and the code does not compile if a
  controller [forgets the error](docs/technical/developer-guide.md#return-the-expected-errors).
- **An invalid object cannot exist.** Values such as `LicensePlate` have their own type, and
  [check their rules](docs/technical/developer-guide.md#make-invalid-objects-impossible) when they are created.
- **The features react to events, and the emails wait in an outbox.** An email server that fails does not stop a
  seat request, and [the email is sent later](docs/technical/notifications.md#emails-go-through-an-outbox).

## Tech stack

- Java 27 and Maven (multi-module)
- Spring Boot 4.2: Web, Security, Validation and Data JDBC
- MariaDB 11.8, with Flyway for the migrations
- Spring Mail for the emails, with Mailpit to see them in development
- Spring Boot Actuator, with Micrometer for the metrics
- OpenTelemetry for the traces and the log, with Grafana to see them
- JWT authentication (Spring Security OAuth2 Resource Server)
- JUnit 6, AssertJ and Mockito for unit tests, ArchUnit for the design rules, and Cucumber with REST Assured for
  acceptance tests
- Testcontainers for the tests of the repositories, against a real MariaDB
- Springdoc for the OpenAPI document of the API, and OpenAPI Generator for the TypeScript client of the web client
- Angular 22 and Angular Material for the web client, with Vitest for its unit tests
- JaCoCo for the coverage of the Java tests
- Spotless with google-java-format for code style, and Prettier for the web client
- Error Prone for bug checks at compile time, with NullAway for the JSpecify annotations

## Getting started

You need **JDK 27**, Maven, **Docker** with Compose, and **Node 26.15.1** or newer, with its `npm`. The repository has
no Maven wrapper. `mvn -v` shows which JDK Maven is using, and `node -v` shows the version of Node. Maven builds the web
client with the `npm` of your system, and [blablakar-web](blablakar-web/README.md#node-version) explains how it checks
the version.

Start the application from the root of the repository:

```shell
make run
```

The web client is at `http://localhost:8080`, and the API at `http://localhost:8080/api`.

`make run` first starts MariaDB in Docker, on port 3306, from
[blablakar-app/compose.local.yaml](blablakar-app/compose.local.yaml). It also starts Mailpit, an email server that
delivers nothing: see the emails of the application at `http://localhost:8025`. Both go on after the application stops:
`make db-stop` stops them and keeps the data, but not the emails. To delete the data too, run
`docker compose --file blablakar-app/compose.local.yaml down --volumes`.

To start it with breakpoints, read [Debug in VS Code](#debug-in-vs-code).

### Try it

Register a user and log in:

```shell
curl -X POST http://localhost:8080/api/v1/user/register \
  -H 'Content-Type: application/json' \
  -d '{"email": "jane@mail.com", "username": "janedoe", "password": "12345ABCDE"}'

curl -X POST http://localhost:8080/api/token -u jane@mail.com:12345ABCDE
```

The login returns the token in `access_token`. Send it in the `Authorization` header of the remaining requests:

```shell
TOKEN=<token>

curl -X POST http://localhost:8080/api/v1/vehicle/ \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{"model": "Dacia Sandero", "seats": 4, "licensePlate": "ES1234BCD"}'
```

Use the `id` of the vehicle to create a trip:

```shell
VEHICLE_ID=<id>

curl -X POST http://localhost:8080/api/v1/trip/ \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "vehicleId": "'"$VEHICLE_ID"'",
    "name": "Murcia - Madrid",
    "date": "2030-01-01T10:00:00+01:00",
    "origin": {"latitude": 38.0053, "longitude": -1.1573},
    "destination": {"latitude": 40.4194, "longitude": -3.6926}
  }'
```

## API

| Method | Path                                 | Token | Description                       |
|--------|--------------------------------------|-------|-----------------------------------|
| `POST` | `/api/v1/user/register`              | No    | Register a user                   |
| `POST` | `/api/token`                         | No    | Log in with HTTP Basic, get a JWT |
| `GET`  | `/api/v1/user`                       | Yes   | Get the current user              |
| `POST` | `/api/v1/vehicle/`                   | Yes   | Create a vehicle                  |
| `GET`  | `/api/v1/vehicle/{vehicleId}`        | Yes   | Get one of your vehicles          |
| `POST` | `/api/v1/trip/`                      | Yes   | Create a trip                     |
| `POST` | `/api/v1/trip/{tripId}/seat-request` | Yes   | Request a seat in a trip          |
| `GET`  | `/api/openapi`                       | Yes   | Get the OpenAPI document          |

Every path of the API starts with `/api/`. The other paths are the web client. The trailing slash is part of the path
where shown. Requests without a valid token and logins with wrong credentials get a `401`.
[Authentication](docs/technical/authentication.md) explains the login, the token and these responses.

The OpenAPI document has the requests, the responses and the limits of each field. It is generated from the controllers,
and it also needs a token. `/api/openapi.yaml` has the same document in YAML:

```shell
curl http://localhost:8080/api/openapi -H "Authorization: Bearer $TOKEN"
```

Dates with time need an offset, such as `2030-01-01T10:00:00+01:00` or `2030-01-01T09:00:00Z`. Responses are always in
**UTC**.

Invalid requests get a `400` with the reason and, for validation errors, the detail of each field:

```json
{
  "timestamp": "2026-01-01T10:00:00Z",
  "reason": "wrong parameters",
  "type": "WRONG_PARAMETERS",
  "error": { "username": "size must be between 5 and 24" }
}
```

The `type` says what went wrong, and does not change when the text of the `reason` does:

| `type`                                              | Status | When                                                |
|-----------------------------------------------------|--------|-----------------------------------------------------|
| `WRONG_PARAMETERS`                                  | `400`  | A field is wrong. `error` has the detail            |
| A business error, as `LICENSE_PLATE_ALREADY_EXISTS` | `400`  | A business rule is not met. `error` is empty        |
| `NOT_FOUND`                                         | `404`  | The item of the path does not exist for the user    |
| `INTERNAL_ERROR`                                    | `500`  | Something unexpected failed                         |

The OpenAPI document lists every `type`.

## Development

Before you change the code, read the [developer guide](docs/technical/developer-guide.md): design rules, common traps
and a checklist for new use cases. The [documentation index](docs/README.md) leads to the rest of the documents,
functional and technical.

### Make commands

The `Makefile` has shortcuts for the usual tasks. Run `make` to list them all.

`make format`, `make lint`, `make test` and `make check-fast` work on the API and on the SPA. If you only changed one of
them, add `-api` or `-web` to the name, which is faster. For example, `make check-fast-web` checks the style of the SPA
and runs its unit tests, without Maven.

To see the full Maven output, add `MVN_FLAGS=`, as in `make test MVN_FLAGS=`. `make bugs` writes the report of each
module to `target/reports/spotbugs.html`. Its findings do not fail the build.

### Secret scan

A Git hook looks for secrets, such as keys and passwords, in each commit, and rejects the commit if it finds one. Turn
it on once in each clone, after you [install gitleaks](https://github.com/gitleaks/gitleaks#installing):

```shell
make hooks
```

The hook only reads the changes that you add to the commit. It never reads the files that stay on your machine, such as
an `.env` that Git ignores.

If it rejects a commit, take the secret out of the file, and add the file again. If the value is public on purpose, such
as a key only for development, add that exact value to [.gitleaks.toml](.gitleaks.toml).

### Debug in VS Code

You need the Extension Pack for Java, and Chrome for the web client. Install the packages of the web client once, with
`npm --prefix blablakar-web ci`. Then choose a configuration in **Run and Debug**:

| Configuration | What it starts                                                                              |
|---------------|---------------------------------------------------------------------------------------------|
| `API`         | The database and Mailpit, as `make db` does, and the application on port 8080, with the `local` profile |
| `SPA`         | The development server of Angular on port 4200, and Chrome                                  |
| `API + SPA`   | Both. When you stop one, the other stops too                                                |

- Stop `make run` before you start `API`, because both use port 8080.
- `SPA` needs the API running. With `API + SPA`, Chrome can open before the API is ready: reload the page if a request
  fails.
- With `API`, port 8080 serves the last build of the web client. Use port 4200 to see your changes in it.
- The server of Angular stops with the debug session. The database and Mailpit go on: stop them with
  `make db-stop`.

The configurations are in [.vscode/launch.json](.vscode/launch.json), and the tasks that they run first in
[.vscode/tasks.json](.vscode/tasks.json). Git ignores the other files of `.vscode`, so your settings stay on your
machine.

### Coverage

`make coverage` writes the coverage report of the Java tests. [Test coverage](docs/technical/coverage.md) explains where
it is and how to read it.

### Continuous integration

Two workflows of GitHub Actions check and publish the project:

| Workflow                                 | Runs                                                   | What it does                          |
|------------------------------------------|--------------------------------------------------------|---------------------------------------|
| [Verify](.github/workflows/verify.yml)   | On each push to `main`, each pull request, and by hand | Checks the API and the SPA            |
| [Release](.github/workflows/release.yml) | By hand                                                | Runs Verify and publishes the version |

Verify runs the same checks as `make check`. It also runs `make openapi`, and fails if the client of the SPA in Git is
not up to date. A change only in the documentation does not start it.

[Deployment](docs/technical/deployment.md#publish-a-version) explains how to publish a version, and how to run its image
in Kubernetes.

### Project structure

| Module                                                   | Content                                                                           |
|----------------------------------------------------------|-----------------------------------------------------------------------------------|
| [`blablakar-core`](blablakar-core/README.md)             | The `domain` and `application` layers, the buses and their unit tests. Plain Java |
| [`blablakar-web`](blablakar-web/README.md)               | The web client: an Angular SPA that Maven builds with npm and packages as a jar   |
| [`blablakar-app`](blablakar-app/README.md)               | The Spring Boot application: the adapters, the configuration and their unit tests |
| [`blablakar-acceptance`](blablakar-acceptance/README.md) | Cucumber acceptance tests that call a running application over HTTP               |

Each Java module has its own package under `com.github.mariocalin.blablakar`: `core`, `app` or `acceptance`. The page of
each module explains its packages, its patterns and how to run its tests.

### Architecture

Each feature is split into three layers:

- `domain`: immutable records that validate themselves, such as `Trip` or `LicensePlate`.
- `application`: use cases, written as commands (writes) and queries (reads), and the repository interfaces.
- adapters, in `app/<feature>`, split by direction:
  - `in`: the adapters that call the application, such as REST controllers and the validation of their requests.
  - `out`: the adapters that the application calls, such as the repository implementations.

Controllers do not call the use cases directly. They send a command or a query through `CommandBus` or `QueryBus`,
which finds its handler. Features also use `QueryBus` to read data from each other, and events to react to what happens
in another one. An event handler reacts by sending a command.

To add a use case, start in [blablakar-core](blablakar-core/README.md#add-a-use-case), go on in
[blablakar-app](blablakar-app/README.md#add-an-endpoint), and follow the
[checklist for a new use case](docs/technical/developer-guide.md#checklist-for-a-new-use-case).

### Configuration

`make run` needs no configuration. To start the application in another environment, you must set at least the key of the
tokens, the database and the email server. [Configuration](docs/technical/configuration.md) has every property, its environment variable
and what each profile changes.

### Metrics

Actuator has the health and the metrics of the application, on its own port. It does not need a token, but it only
answers to requests from the same machine:

```shell
curl http://localhost:8081/actuator/health
curl http://localhost:8081/actuator/metrics
curl "http://localhost:8081/actuator/metrics/blablakar.commands?tag=command:CreateTripCommand&tag=ending:rejected"
```

`blablakar.commands` counts the commands and measures their time. Its `ending` is `done`, `rejected` or `failed`. It
appears after the first command. The metrics are in memory, so they start again with the application.

## License

[MIT](LICENSE). You can use, change and share the code if you keep the copyright notice.
