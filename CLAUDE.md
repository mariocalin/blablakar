# Blablakar

REST API for sharing car trips. It is a showcase of clean code and clean architecture in Java, so readable code matters
more than clever or short code.

The design rules, the traps and the checklist for new use cases are in the developer guide. Follow it:

@docs/technical/developer-guide.md

Read these when you need them:

- [README.md](README.md): setup, API and project structure.
- [docs/README.md](docs/README.md): the index of the documentation. Start here to find any other document.
- [docs/functional/specification.md](docs/functional/specification.md): what the product should do. Read it before you
  add or change a business rule.
- [docs/functional/project-status.md](docs/functional/project-status.md): what is implemented.
- [docs/technical/web-client.md](docs/technical/web-client.md): structure, rules and traps of the Angular SPA. Read it
  before you change `blablakar-web`, or an endpoint that the SPA uses.

## Commands

Use the `make` targets listed in the README. There is no Maven wrapper.

- After a change in Java code: `make format`, then `make test`.
- After a change in `blablakar-web`: `make format`, then `npm --prefix blablakar-web test` and
  `npm --prefix blablakar-web run build`. The build also checks the types of the templates.
- One test class: `mvn -q test -pl blablakar-core -Dtest=TripTest`. For a test of `blablakar-app`, add `-am` and
  `-Dsurefire.failIfNoSpecifiedTests=false`, as in
  `mvn -q test -pl blablakar-app -am -Dtest=TripControllerTest -Dsurefire.failIfNoSpecifiedTests=false`.
- Before you say that a feature is finished: `make check`. It needs Docker. It starts the application on port 9090,
  with an empty database, and stops both.

## Changes

- Look at a similar class before you write a new one. `CreateTripCommandHandler` and `TripController` are good models.
- Change only what the task needs. If you find something else to improve, mention it instead of fixing it.
- Ask before you add a dependency.

## Commits

On top of the types in the developer guide:

- Write the subject in the imperative, with a capital letter and no final period: `fix: Use UTC for the current date`.
- For upgrades, give both versions: `build: Upgrade guava from 32.1.3 to 33.8.0`.
- If the reason is not obvious, add a short body that explains why. Wrap it at 72 characters.
- Put one change in each commit.

## Documentation

- Write in English, with short sentences and common words. Address the reader as "you".
- Wrap Markdown at 120 characters.
- Add each new document to the index, `docs/README.md`, and start it with the link back to it.
- Add each new property to [docs/technical/configuration.md](docs/technical/configuration.md).
- Explain each thing in one place and link to it from the others.
- If the code differs from the functional specification, add it to the list in
  [docs/functional/project-status.md](docs/functional/project-status.md).
