# Test coverage

[Documentation](../README.md) / Technical

How to generate the coverage report of the Java tests, where to find it and how to read it.
[JaCoCo](https://www.jacoco.org/jacoco/) measures which lines and branches the tests run.

## Generate the report

You need Docker, because the integration tests start a MariaDB. From the root of the repository, run:

```shell
make coverage
```

It runs the unit and integration tests of `blablakar-core` and `blablakar-app`, and then writes the report. If a test
fails, there is no new report. The other `make` targets do not measure the coverage.

## Open the report

The report is in `blablakar-app/target/site/jacoco-aggregate`:

| File         | Use                                                            |
|--------------|----------------------------------------------------------------|
| `index.html` | For the browser. It goes from each module to its lines of code |
| `jacoco.xml` | For other tools, such as SonarQube                             |
| `jacoco.csv` | The numbers of each class, for a spreadsheet or a script       |

Maven also writes a report in `blablakar-core/target` and another in `blablakar-web/target`. Ignore them: they are not
complete. Git ignores all the reports, and `make clean` deletes them.

## Read the report

In the code of a class, the color of each line says what the tests run:

- **Green**: all of the line.
- **Yellow**: only some of its branches, such as one side of an `if`.
- **Red**: nothing.

Keep this in mind:

- The tests of one module also count for the code of the other.
- The acceptance tests do not count, because they call an application that runs in another process. Code that only they
  check, such as the permissions, can be red.
- A green line only means that a test runs it, not that a test checks its result.
- There is no minimum, so a low coverage does not fail the build. Use the report to find code without tests.
