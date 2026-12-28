# Tracing

[Documentation](../README.md) / Technical

A trace shows what a request did: the endpoint, its commands, the commands that their events caused, and the time of
each one. The application creates the traces with OpenTelemetry, [Tempo](https://grafana.com/oss/tempo/) keeps them,
and [Grafana](https://grafana.com/oss/grafana/) shows them.

## See the traces

```shell
make e2e          # start the cloud and run the tests against it, which also creates traces
make cloud        # only start the cloud, to use it by hand
make cloud-stop   # stop it, and delete its data, its traces and its log
```

Open `http://localhost:3000`, which needs no login. The first page is the dashboard of Blablakar, with the log, the
endings of the commands and the last requests to the API. Its filters look for a text, a level, or the id of a request
or a trace in the log.

For other searches of traces, go to "Explore" and choose the data source "Tempo". In the tab "TraceQL", write what you
look for:

| Query                                                    | What it finds                             |
|----------------------------------------------------------|-------------------------------------------|
| `{ resource.service.name = "blablakar" }`                | Every trace                               |
| `{ span.command.tripId = "<id>" }`                       | The commands that received that trip      |
| `{ name = "CreateTripCommand" && span.ending = "done" }` | The commands of one type, by their ending |
| The id of a trace                                        | That trace                                |

The metrics are not sent to Grafana. The [README](../../README.md#metrics) shows how to read them.

This is the trace of a seat request:

```text
http post /api/v1/trip/{tripId}/seat-request
└─ RequestSeatCommand            command.tripId, command.userId, ending
   └─ SendNotificationCommand    command.recipientId, command.type, command.tripId, ending
```

### See the log

The local cloud also sends the log of the application to Grafana, where [Loki](https://grafana.com/oss/loki/) keeps it.
The dashboard shows it. For other searches, go to "Explore", choose the data source "Loki" and write a query in the
"Code" mode:

| Query                                                     | What it finds                         |
|-----------------------------------------------------------|---------------------------------------|
| `{service_name="blablakar"}`                              | Every line                            |
| `{service_name="blablakar"} \|= "CreateTripCommand"`      | The lines with a text                 |
| `{service_name="blablakar"} \| detected_level="error"`    | The lines of a level                  |
| `{service_name="blablakar"} \| requestId="<id>"`          | All that happened in a request        |
| `{service_name="blablakar"} \| trace_id="<id>"`           | All that happened in a trace          |

Each line of a request has a link to its trace, and each span has a link to its lines. The lines of the start of the
application are only in its console: `docker compose --file compose.cloud.yaml logs app`.

### Change the dashboard

The dashboard is in [grafana/blablakar.json](../../grafana/blablakar.json). `make cloud-stop` deletes what you change in
the page, so export the dashboard as JSON and replace the file to keep it.

## What a command shows

`TracingCommandBus` adds a span for each command, so a new use case needs no code. The span has these tags:

| Tag              | Value                                                                        |
|------------------|------------------------------------------------------------------------------|
| `ending`         | `done`, `rejected` or `failed`, as in the [metrics](../../README.md#metrics) |
| `rejection`      | The value of the error enum, if the command is rejected                      |
| `command.<name>` | A component of the command that has `@Traced`                                |
| `result.<name>`  | A component of the returned value that has `@Traced`, such as the new id     |

Only a command that throws an exception is an error in Grafana, with its stack trace. A rejected command is an expected
ending.

To show a component, add `@Traced` to it, as `CreateTripCommand` does. **Never use it in personal data or secrets**,
such as an email, a username, a password, a license plate, a location or a text that the user writes. A component
without `@Traced` is never shown, so a forgotten annotation hides data instead of publishing it. Ids, dates, numbers and
enums are good candidates.

## The local cloud

[compose.cloud.yaml](../../compose.cloud.yaml) starts what a cloud would have, only on this machine:

| Container | What it is                                                       | Address                  |
|-----------|------------------------------------------------------------------|--------------------------|
| `app`     | The image of the [Dockerfile](../../Dockerfile)                  | `http://localhost:8090`  |
| `mariadb` | An empty database in memory                                      | Only for the application |
| `mailpit` | The email server, which [delivers nothing](notifications.md#the-emails-of-your-machine-go-to-mailpit) | `http://localhost:8027`  |
| `grafana` | Grafana, Tempo and Loki, in the image `grafana/otel-lgtm`        | `http://localhost:3000`  |

The configuration of the application comes from environment variables, as in a real cloud. The application uses the
`acceptance` profile, which sends the emails to Mailpit without TLS, so do not copy that part to a real environment.

`make e2e` runs the acceptance tests and `TracesTest`, which looks for the traces in Tempo, through Grafana. The cloud
stays on after the tests, so you can look at the traces. It is not part of `make check`.

## Configuration

[Traces and log](configuration.md#traces-and-log) has the properties that say where to send the traces and the log, and
which part of the traces to send. By default, nothing is sent. The local cloud sends every trace.

## Decisions

- **`TracingCommandBus` wraps `SpringCommandBus`** instead of being a pre-handler and a post-handler. A span has to be
  open while the command runs, so that what happens inside is its child, and those handlers do not get the data of the
  command.
- **The queries have no span of their own**, nor the SQL. They are part of the time of the command or the request.
- **The search for pending emails has no trace**, because it runs every few seconds. The email of a notification is sent
  there, so it is not in the trace of the request.
- **`LogExporter` connects Logback with OpenTelemetry** in Java instead of in a `logback-spring.xml`, so the
  environments that do not send the log keep the configuration of Spring Boot.
