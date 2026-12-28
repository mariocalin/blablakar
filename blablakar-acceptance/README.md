# blablakar-acceptance

[Documentation](../docs/README.md) / Modules

The acceptance tests of Blablakar. They describe the business rules in Cucumber scenarios and check them against a
running application over HTTP.

This module has no production code and does not depend on the other modules. It only knows the API and the emails, as a
real client does, so a test here never breaks because of a change inside the application, only because of a change in its
behavior.

This page explains the patterns of the module. For the rest of the test rules, read the
[developer guide](../docs/technical/developer-guide.md#tests).

## Run the tests

`make acceptance` builds the application, starts it on port 9090 with the `acceptance` profile, and an empty database
and an email server in Docker, from [compose.yaml](compose.yaml), runs the tests and stops everything. If port 9090 is
already in use, it stops with an error. The log of the application is in `blablakar-app/target/acceptance-application.log`.

To run the tests against an application that is already running:

```shell
mvn test -pl blablakar-acceptance                                         # http://localhost:9090
mvn test -pl blablakar-acceptance -Dblablakar.url=http://localhost:8080 \
  -Dmailpit.url=http://localhost:8025                                     # the application of make run
```

`mailpit.url` is the page of the email server that the application uses. By default, it is the one of `compose.yaml`.

To start the application as `make acceptance` does, with the `acceptance` profile on port 9090:

```shell
docker compose --file blablakar-acceptance/compose.yaml up --detach --wait
mvn spring-boot:run -pl blablakar-app -am -Dspring-boot.run.profiles=acceptance
```

`mvn verify` without `-pl` also runs these tests, so it fails if the application is not running.

`make e2e` runs them against [a local copy of the cloud](../docs/technical/tracing.md#the-local-cloud). It also runs
`TracesTest`, which is not a scenario: it checks the traces of the application in Grafana, and only runs with
`-Dgrafana.url`.

## Three layers

A test is split into three layers. Each one hides the details of the next one:

| Layer        | Where                         | Knows about                                          |
|--------------|-------------------------------|------------------------------------------------------|
| Scenarios    | `src/test/resources/features` | The business rules only, in the words of the product |
| Steps        | `steps/*Steps`                | The data of each request and what to check           |
| API clients  | `api/BlablakarApi`            | Paths, HTTP methods, JSON and the token              |
|              | `api/MailpitApi`              | How to read the emails that the application sends    |

So a scenario does not change when a path changes, and a step does not change when the way to send the token changes.
Keep each detail in its layer:

- A `.feature` file has no paths, status codes or JSON. Name each scenario after the rule it checks.
- `BlablakarApi` has one method for each endpoint and nothing else. It sends the token in every request once it has one.
- A step calls `BlablakarApi`, keeps the response, and checks it with `RestAssuredResponseAssert`.

Rejections share the step `Then the request is rejected because "<reason>"` of `CommonSteps`. Use it for every business
error, so that they are all checked in the same way.

## How a scenario runs

Cucumber creates new instances of the step classes, `BlablakarApi` and `ScenarioState` for each scenario, with
PicoContainer. A step class asks for the objects it needs in its constructor, and every step class of the scenario gets
the same instances.

That is how steps of different classes work together. `ScenarioState` keeps the response of the last action, which the
`Then` steps check, and the ids that later steps need. For example, a `Given` step of the vehicle steps creates a
vehicle and saves its id there, and a step of the trip steps reads it.

Nothing is kept from one scenario to the next in the test code. The application, however, is the same for all
scenarios: its data stays. Use random data for anything that must be unique, such as usernames, emails and license
plates. Put the generators that more than one step class needs in `Model`.

## Write a scenario

[Add a Cucumber feature](../docs/technical/acceptance-feature.md) explains the process step by step, with an example.
