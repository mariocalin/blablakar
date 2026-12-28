# Documentation

The entry point to the documentation of Blablakar. Each document explains one subject and links to the ones that go on
from it. The first line of each one brings you back here.

To start the application and try the API, read the [README](../README.md) of the project first. It also explains how to
[debug it in VS Code](../README.md#debug-in-vs-code).

## Where to start

| You want to                   | Read, in this order                                                                                                                         |
|-------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|
| Know what the product does    | [Functional specification](functional/specification.md), [Project status](functional/project-status.md)                                     |
| Change the Java code          | [Developer guide](technical/developer-guide.md), [blablakar-core](../blablakar-core/README.md), [blablakar-app](../blablakar-app/README.md) |
| Change the web client         | [blablakar-web](../blablakar-web/README.md), [Web client](technical/web-client.md)                                                          |
| Write an acceptance test      | [blablakar-acceptance](../blablakar-acceptance/README.md), [Add a Cucumber feature](technical/acceptance-feature.md)                        |
| Run the application somewhere | [Deployment](technical/deployment.md), [Configuration](technical/configuration.md), [Tracing](technical/tracing.md)                         |

## Functional

What the product should do, without technical details.

| Document                                                | Content                                                                        |
|---------------------------------------------------------|--------------------------------------------------------------------------------|
| [Functional specification](functional/specification.md) | The features, their requirements with ids, and the vocabulary                  |
| [Project status](functional/project-status.md)          | Which requirements are implemented, and the differences from the specification |

## Technical

How the product is built. The developer guide has the rules for all the code, and the others explain one part of it.

| Document                                                  | Content                                                          |
|-----------------------------------------------------------|------------------------------------------------------------------|
| [Developer guide](technical/developer-guide.md)           | The design rules, the traps and the checklist for a new use case |
| [Configuration](technical/configuration.md)               | The properties, their environment variables and the profiles     |
| [Deployment](technical/deployment.md)                     | The Docker image, the releases and Kubernetes                    |
| [Changelog](../CHANGELOG.md)                              | What changed in each version. The release workflow writes it     |
| [Authentication](technical/authentication.md)             | The login, the token and the `401` responses                     |
| [Notifications](technical/notifications.md)               | The events, the email outbox and how to add a channel            |
| [Tracing](technical/tracing.md)                           | The traces, the log in Grafana and the local copy of a cloud     |
| [Web client](technical/web-client.md)                     | The structure, the rules and the traps of the Angular SPA        |
| [Add a Cucumber feature](technical/acceptance-feature.md) | The steps from a requirement to a passing acceptance test        |
| [Test coverage](technical/coverage.md)                    | The coverage report of the Java tests, and how to read it        |

## Modules

The page of each module is next to its code. It explains its packages, its patterns and its tests.

| Module                                                    | Content                                       |
|-----------------------------------------------------------|-----------------------------------------------|
| [blablakar-core](../blablakar-core/README.md)             | The domain and the use cases, in plain Java   |
| [blablakar-app](../blablakar-app/README.md)               | The Spring Boot application and its adapters  |
| [blablakar-web](../blablakar-web/README.md)               | The web client, and how Maven builds it       |
| [blablakar-acceptance](../blablakar-acceptance/README.md) | The Cucumber tests of the running application |

## Add a document

1. Write it in `functional` if it says what the product does, or in `technical` if it says how it is built.
2. Start it with the link to this page, as the others do.
3. Add it to its table here, and link it from the documents that lead to it.
