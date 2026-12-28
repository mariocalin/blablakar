# Configuration

[Documentation](../README.md) / Technical

The properties of the application, how you set them and what each profile changes. To start the application on your
machine you do not need to set any of them: `make run` uses the `local` profile.

## Set a property

Every property can be an environment variable. To get its name, change the dots to underscores, remove the hyphens and
use capital letters: `email.dispatch-delay` is `EMAIL_DISPATCHDELAY`.

If a property has a value in more than one place, the first one of this list wins:

1. An argument of the command line, such as `--server.port=8090`.
2. An environment variable, such as `SERVER_PORT=8090`.
3. The file of the active profile, such as `application-local.properties`.
4. `application.properties`, which has the values for every environment.

The files are in `blablakar-app/src/main/resources`. The application reads the configuration only when it starts.

## Start without a profile

The `jar` has no active profile, so you must set these six properties:

```shell
JWT_SECRET=$(openssl rand -base64 32) \
SPRING_DATASOURCE_URL=jdbc:mariadb://<host>:3306/<database> \
SPRING_DATASOURCE_USERNAME=<user> \
SPRING_DATASOURCE_PASSWORD=<password> \
SPRING_MAIL_HOST=<host> \
EMAIL_FROM=<address> \
java -jar blablakar-app/target/blablakar-app.jar
```

The [Docker image](deployment.md#what-the-image-needs) needs the same ones.

`make build` creates the `jar`. This example creates a new key each time, which makes the tokens issued before stop
working. In a real environment, create the key once and keep it with your secrets. Never write it in the repository.

## Properties

"Required" means that there is no default, and the application does not start without a value.

### Server

| Property                    | Environment variable        | Default     | Description                                   |
|-----------------------------|-----------------------------|-------------|-----------------------------------------------|
| `server.port`               | `SERVER_PORT`               | `8080`      | Port of the API and the web client            |
| `management.server.port`    | `MANAGEMENT_SERVER_PORT`    | `8081`      | Port of the health and the metrics            |
| `management.server.address` | `MANAGEMENT_SERVER_ADDRESS` | `127.0.0.1` | Address where the port of the metrics listens |

The port of the metrics needs no token, so by default it only answers to the same machine or container. Before you
change its address, make sure that nobody else can reach it. [Metrics](../../README.md#metrics) shows how to read them.

The port of the API also has `/livez` and `/readyz`, without a token, for the
[probes of Kubernetes](deployment.md#what-the-image-needs). They only say whether the application is up.

### Tokens

| Property         | Environment variable | Default        | Description                                   |
|------------------|----------------------|----------------|-----------------------------------------------|
| `jwt.secret`     | `JWT_SECRET`         | Required       | Key that signs the tokens. **It is a secret** |
| `jwt.expiration` | `JWT_EXPIRATION`     | `3600000` (1h) | How long a token is valid                     |

`jwt.secret` is in Base64 and has at least 256 bits. All the instances of the application need the same one.
[Authentication](authentication.md#configuration) explains what happens when you change it.

### Database

| Property                                      | Environment variable                         | Default  | Description                              |
|-----------------------------------------------|----------------------------------------------|----------|------------------------------------------|
| `spring.datasource.url`                       | `SPRING_DATASOURCE_URL`                      | Required | JDBC address of the MariaDB database     |
| `spring.datasource.username`                  | `SPRING_DATASOURCE_USERNAME`                 | Required | User of the database                     |
| `spring.datasource.password`                  | `SPRING_DATASOURCE_PASSWORD`                 | Required | Password of the user. **It is a secret** |
| `spring.datasource.hikari.connection-timeout` | `SPRING_DATASOURCE_HIKARI_CONNECTIONTIMEOUT` | `5000`   | Milliseconds to wait for a connection    |

The user must be able to create and change tables, because the application runs the
[migrations](developer-guide.md#change-the-database-with-migrations) when it starts.

### Emails

| Property               | Environment variable   | Default  | Description                                    |
|------------------------|------------------------|----------|------------------------------------------------|
| `email.from`           | `EMAIL_FROM`           | Required | Address that sends the emails                  |
| `email.dispatch-delay` | `EMAIL_DISPATCHDELAY`  | `5s`     | Wait between two searches for emails to send   |
| `spring.mail.host`     | `SPRING_MAIL_HOST`     | Required | Name of the SMTP server                        |
| `spring.mail.port`     | `SPRING_MAIL_PORT`     | `587`    | Port of the SMTP server                        |
| `spring.mail.username` | `SPRING_MAIL_USERNAME` | None     | User of the server, if it needs one            |
| `spring.mail.password` | `SPRING_MAIL_PASSWORD` | None     | Password of that user. **It is a secret**      |

The server must accept TLS, with `STARTTLS`. If it does not, the emails are not sent. `/actuator/health` also checks the
connection with the server. The [email outbox](notifications.md#emails-go-through-an-outbox) explains when an email is
tried again.

### Traces and log

| Property                                                | Environment variable                                    | Default                   | Description                          |
|---------------------------------------------------------|---------------------------------------------------------|---------------------------|--------------------------------------|
| `management.opentelemetry.tracing.export.otlp.endpoint` | `MANAGEMENT_OPENTELEMETRY_TRACING_EXPORT_OTLP_ENDPOINT` | None: they are not sent   | Where to send the traces             |
| `management.opentelemetry.logging.export.otlp.endpoint` | `MANAGEMENT_OPENTELEMETRY_LOGGING_EXPORT_OTLP_ENDPOINT` | None: only in the console | Where to send the log                |
| `management.tracing.sampling.probability`               | `MANAGEMENT_TRACING_SAMPLING_PROBABILITY`               | `0.1`                     | Part of the traces, from `0` to `1`  |
| `logging.level.com.github.mariocalin.blablakar`         | `LOGGING_LEVEL_COM_GITHUB_MARIOCALIN_BLABLAKAR`         | `info`                    | Lowest level of the log of Blablakar |

The [developer guide](developer-guide.md#log-what-happened-and-never-personal-data) explains the levels.

### Durations

`jwt.expiration` and `email.dispatch-delay` accept a unit, such as `200ms`, `5s`, `10m` or `1h`. A number without a unit
is in milliseconds.

## Properties that you should not change

The other properties of `application.properties` are part of the design, not of the environment. For example,
`spring.datasource.hikari.transaction-isolation` protects
[the transactions](developer-guide.md#one-transaction-for-each-use-case), and `springdoc.api-docs.path` keeps the
OpenAPI document behind the token. The comments of the file give the reasons.

## Profiles

A profile is a group of values for one use. Choose it with `SPRING_PROFILES_ACTIVE`:

| Profile      | Used by                                        | What it is for                              |
|--------------|------------------------------------------------|---------------------------------------------|
| None         | The `jar` and the Docker image                 | Real environments: you set what is required |
| `local`      | `make run` and the debugger of VS Code         | Development on your machine                 |
| `acceptance` | `make acceptance`, `make cloud` and `make e2e` | The acceptance tests                        |

These are the values that they change:

| Property                                        | `local`                     | `acceptance`                |
|-------------------------------------------------|-----------------------------|-----------------------------|
| `server.port`                                   | `8080`                      | `9090`                      |
| `management.server.port`                        | The default                 | `9091`                      |
| `jwt.secret`                                    | A public key                | A public key                |
| `spring.datasource.*`                           | The database on port `3306` | The database on port `3307` |
| `email.from`                                    | `no-reply@blablakar.test`   | `no-reply@blablakar.test`   |
| `email.dispatch-delay`                          | The default                 | `200ms`                     |
| `spring.mail.*`                                 | Mailpit on port `1025`      | Mailpit on port `1026`      |
| `logging.level.com.github.mariocalin.blablakar` | `debug`                     | The default                 |

**Do not use these profiles in a real environment.** Their key and their passwords are public in this repository, so
anybody could sign a valid token. They also send the emails without TLS.

Each profile has the database and the email server of its own Compose file:
[blablakar-app/compose.local.yaml](../../blablakar-app/compose.local.yaml) for `local`, and
[blablakar-acceptance/compose.yaml](../../blablakar-acceptance/compose.yaml) for `acceptance`.
[compose.cloud.yaml](../../compose.cloud.yaml) is an example of an application that gets its configuration from
environment variables, for [the local cloud](tracing.md#the-local-cloud).

## Add a property

1. Give it a value in `application.properties` if every environment can use the same one. If not, leave it without a
   default, so that the application does not start until somebody sets it.
2. Read it with a record that validates it, as `JwtProperties` does.
3. Add it to the tables of this page.
